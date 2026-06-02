package com.example.ecosortai.viewmodel

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecosortai.data.GeminiHelper
import com.example.ecosortai.data.OverpassHelper
import com.example.ecosortai.model.BinLocation
import com.example.ecosortai.model.CommunityPost
import com.example.ecosortai.model.PostComment
import com.example.ecosortai.model.UserProfile
import com.example.ecosortai.model.WasteItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

class EcoSortViewModel : ViewModel() {
    private var auth: FirebaseAuth? = null
    private var db: FirebaseFirestore? = null
    private var prefs: SharedPreferences? = null

    // Brand and Account flows
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _scannedItem = MutableStateFlow<WasteItem?>(null)
    val scannedItem: StateFlow<WasteItem?> = _scannedItem.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Bins & Maps Geolocation flows
    private val _nearbyBins = MutableStateFlow<List<BinLocation>>(emptyList())
    val nearbyBins: StateFlow<List<BinLocation>> = _nearbyBins.asStateFlow()

    private val _isLoadingBins = MutableStateFlow(false)
    val isLoadingBins: StateFlow<Boolean> = _isLoadingBins.asStateFlow()

    private val _userLocation = MutableStateFlow<Pair<Double, Double>>(Pair(37.7749, -122.4194)) // Defaults to SF
    val userLocation: StateFlow<Pair<Double, Double>> = _userLocation.asStateFlow()

    // Gemini API key settings & Onboarding states
    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    // Comments flow
    private val _activeComments = MutableStateFlow<List<PostComment>>(emptyList())
    val activeComments: StateFlow<List<PostComment>> = _activeComments.asStateFlow()

    // Local fallback database for offline/no-firebase test runs
    private val localPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    private val localComments = MutableStateFlow<Map<String, List<PostComment>>>(emptyMap())
    private var isFirebaseHealthy = false

    init {
        try {
            auth = FirebaseAuth.getInstance()
            db = FirebaseFirestore.getInstance()
            isFirebaseHealthy = true
        } catch (e: Throwable) {
            e.printStackTrace()
            isFirebaseHealthy = false
            auth = null
            db = null
        }

        try {
            checkUser()
        } catch (e: Throwable) {
            e.printStackTrace()
            setLocalGuestProfile()
        }

        try {
            loadCommunityPosts()
        } catch (e: Throwable) {
            e.printStackTrace()
            loadLocalPosts()
        }
    }

    fun initPrefs(context: Context) {
        try {
            if (prefs == null) {
                prefs = context.getSharedPreferences("ecosort_prefs", Context.MODE_PRIVATE)
                _apiKey.value = prefs?.getString("gemini_api_key", "") ?: ""
                _onboardingCompleted.value = prefs?.getBoolean("onboarding_completed", false) ?: false
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun setOnboardingCompleted(completed: Boolean) {
        try {
            prefs?.edit()?.putBoolean("onboarding_completed", completed)?.apply()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        _onboardingCompleted.value = completed
    }

    fun saveApiKey(key: String) {
        try {
            prefs?.edit()?.putString("gemini_api_key", key)?.apply()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        _apiKey.value = key
    }

    fun setLocation(lat: Double, lon: Double) {
        _userLocation.value = Pair(lat, lon)
    }

    fun checkUser() {
        try {
            val activeAuth = auth
            val activeDb = db
            if (isFirebaseHealthy && activeAuth != null && activeDb != null) {
                val user = activeAuth.currentUser
                if (user != null) {
                    viewModelScope.launch {
                        try {
                            val doc = activeDb.collection("users").document(user.uid).get().await()
                            if (doc.exists()) {
                                _userProfile.value = UserProfile(
                                    uid = user.uid,
                                    name = doc.getString("name") ?: user.displayName ?: "User",
                                    email = user.email ?: "",
                                    photoUrl = user.photoUrl?.toString(),
                                    totalItemsSorted = doc.getLong("totalItemsSorted")?.toInt() ?: 0,
                                    co2SavedKg = doc.getDouble("co2SavedKg")?.toFloat() ?: 0f,
                                    dailyStreak = doc.getLong("dailyStreak")?.toInt() ?: 1
                                )
                            } else {
                                val newUser = UserProfile(user.uid, user.displayName ?: "Eco Warrior", user.email ?: "", user.photoUrl?.toString())
                                activeDb.collection("users").document(user.uid).set(newUser).await()
                                _userProfile.value = newUser
                            }
                        } catch (e: Throwable) {
                            e.printStackTrace()
                            // Fallback to local profile in case of connection failure
                            _userProfile.value = UserProfile(user.uid, user.displayName ?: "Eco Warrior", user.email ?: "", null)
                        }
                    }
                } else {
                    _userProfile.value = null
                }
            } else {
                setLocalGuestProfile()
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            setLocalGuestProfile()
        }
    }

    private fun setLocalGuestProfile() {
        _userProfile.value = UserProfile(
            uid = "guest_uid_123",
            name = "Eco Warrior (Guest)",
            email = "guest@ecosort.ai",
            photoUrl = null,
            totalItemsSorted = 4,
            co2SavedKg = 1.8f,
            dailyStreak = 3
        )
    }

    fun signInAsGuest(name: String) {
        _userProfile.value = UserProfile(
            uid = "guest_uid_123",
            name = name.ifBlank { "Eco Warrior" },
            email = "guest@ecosort.ai",
            photoUrl = null,
            totalItemsSorted = 0,
            co2SavedKg = 0f,
            dailyStreak = 1
        )
        try {
            loadCommunityPosts()
        } catch (e: Throwable) {
            e.printStackTrace()
            loadLocalPosts()
        }
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        _userProfile.value = null
    }

    fun analyzeImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentKey = _apiKey.value
                val jsonString = GeminiHelper.analyzeWaste(bitmap, currentKey)

                if (jsonString == "SIMULATE") {
                    _isLoading.value = false
                    return@launch
                }

                val json = JSONObject(jsonString)
                val wasteItem = WasteItem(
                    item = json.optString("item", "Unidentified Item"),
                    category = json.optString("category", "Landfill"),
                    binType = json.optString("binType", "General Waste"),
                    instructions = json.optString("instructions", "No instructions available"),
                    impact = json.optString("impact", "Carbon lifecycle calculations unknown"),
                    description = json.optString("description", "No description provided")
                )
                _scannedItem.value = wasteItem
                updateUserStats(wasteItem)
            } catch (e: Throwable) {
                e.printStackTrace()
                _scannedItem.value = WasteItem(
                    item = "Unidentified Item",
                    category = "Landfill",
                    binType = "General Waste Bin",
                    instructions = "Could not reach Gemini API. Please configure your API key in the Account settings.",
                    impact = "0.0kg CO2",
                    description = "Connection error: ${e.localizedMessage}"
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun simulateAnalysis(item: String, category: String) {
        val mockItem = when (category) {
            "Recycle" -> WasteItem(
                item = item,
                category = "Recycle",
                binType = "Blue Recycling Bin",
                instructions = "1. Empty any liquid content.\n2. Rinse with clean water.\n3. Squash container to conserve space.\n4. Drop into blue recycling bin.",
                impact = "Saves approximately 0.5kg of carbon emissions and prevents marine plastic pollution.",
                description = "This item is made of high-density polymers or recyclable aluminum, which can be fully processed into raw pellets for manufacturing."
            )
            "Compost" -> WasteItem(
                item = item,
                category = "Compost",
                binType = "Green Organic Compost Bin",
                instructions = "1. Remove any plastic stickers, tags or metal ties.\n2. Chop into smaller pieces if possible to accelerate composting.\n3. Drop into organic/green waste bin.",
                impact = "Saves 0.3kg CO2 by preventing landfill methane formation and produces nutrient-rich organic soil.",
                description = "Organic food waste decomposes naturally in aerated conditions, returning vital minerals to the ecosystem instead of rotting in landfills."
            )
            "Special" -> WasteItem(
                item = item,
                category = "Special",
                binType = "Electronic or Hazardous Waste Dropoff",
                instructions = "1. Handle with care; do not puncture batteries or break bulbs.\n2. Place in a cardboard box or dry container.\n3. Locate and deliver to the nearest E-Waste collection terminal.",
                impact = "Saves 1.2kg of toxic heavy metals from contaminating groundwater systems.",
                description = "This item contains complex materials (heavy metals, lithium, lithium-ion, acids) which are hazardous to landfill systems but rich in recyclable gold, copper, and cobalt."
            )
            else -> WasteItem(
                item = item,
                category = "Landfill",
                binType = "Grey General Waste Trash Can",
                instructions = "1. Wrap secure in case of jagged edges.\n2. Place inside normal household garbage bag.\n3. Throw into standard grey trash can.",
                impact = "Generates 0.2kg of CO2 equivalent in long-term waste pileups.",
                description = "This item is composite or highly contaminated plastic, making it economically unviable to recycle. It must be landfilled or incinerated."
            )
        }
        
        _scannedItem.value = mockItem
        viewModelScope.launch {
            try {
                updateUserStats(mockItem)
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun updateUserStats(item: WasteItem) {
        val currentProfile = _userProfile.value ?: return
        val newCount = currentProfile.totalItemsSorted + 1
        
        val addedCo2 = when(item.category) {
            "Recycle" -> 0.5f
            "Compost" -> 0.3f
            "Special" -> 1.2f
            else -> 0.0f
        }
        val newCo2 = currentProfile.co2SavedKg + addedCo2
        
        val currentStreak = currentProfile.dailyStreak
        val newStreak = if (newCount % 3 == 0) currentStreak + 1 else currentStreak

        val activeDb = db
        if (isFirebaseHealthy && activeDb != null && currentProfile.uid != "guest_uid_123") {
            try {
                activeDb.collection("users").document(currentProfile.uid)
                    .update(
                        "totalItemsSorted", newCount,
                        "co2SavedKg", newCo2,
                        "dailyStreak", newStreak
                    ).await()
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
            
        _userProfile.value = currentProfile.copy(
            totalItemsSorted = newCount,
            co2SavedKg = newCo2,
            dailyStreak = newStreak
        )
    }

    fun fetchNearbyBins(radiusKm: Double, category: String) {
        viewModelScope.launch {
            _isLoadingBins.value = true
            try {
                val (lat, lon) = _userLocation.value
                val bins = OverpassHelper.fetchNearbyBins(lat, lon, radiusKm, category)
                _nearbyBins.value = bins
            } catch (e: Throwable) {
                e.printStackTrace()
            } finally {
                _isLoadingBins.value = false
            }
        }
    }

    fun loadCommunityPosts() {
        val activeDb = db
        if (isFirebaseHealthy && activeDb != null) {
            try {
                activeDb.collection("posts")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, e ->
                        if (e != null || snapshot == null) {
                            loadLocalPosts()
                            return@addSnapshotListener
                        }
                        try {
                            val posts = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(CommunityPost::class.java)?.copy(id = doc.id)
                            }
                            if (posts.isEmpty()) {
                                loadLocalPosts()
                            } else {
                                _communityPosts.value = posts
                            }
                        } catch (err: Throwable) {
                            err.printStackTrace()
                            loadLocalPosts()
                        }
                    }
            } catch (e: Throwable) {
                e.printStackTrace()
                loadLocalPosts()
            }
        } else {
            loadLocalPosts()
        }
    }

    private fun loadLocalPosts() {
        try {
            if (localPosts.value.isEmpty()) {
                val initialLocal = listOf(
                    CommunityPost(
                        id = "local_p1",
                        userName = "Jessica Green",
                        userPhoto = null,
                        itemSorted = "Aluminum Coke Cans",
                        category = "Recycle",
                        likes = 12,
                        commentsCount = 2,
                        timestamp = System.currentTimeMillis() - 3600000
                    ),
                    CommunityPost(
                        id = "local_p2",
                        userName = "Marc Finch",
                        userPhoto = null,
                        itemSorted = "Fruit Salad Peelings",
                        category = "Compost",
                        likes = 8,
                        commentsCount = 1,
                        timestamp = System.currentTimeMillis() - 7200000
                    ),
                    CommunityPost(
                        id = "local_p3",
                        userName = "Sophia Croft",
                        userPhoto = null,
                        itemSorted = "Dead Alkaline Batteries",
                        category = "Special",
                        likes = 15,
                        commentsCount = 3,
                        timestamp = System.currentTimeMillis() - 14400000
                    )
                )
                localPosts.value = initialLocal
                
                localComments.value = mapOf(
                    "local_p1" to listOf(
                        PostComment("c1", "Eco Dave", null, "Awesome work rinsing them out!"),
                        PostComment("c2", "Green Sally", null, "Every single can counts!")
                    ),
                    "local_p2" to listOf(
                        PostComment("c3", "Farmer Bob", null, "This is going to make rich organic compost! Great work.")
                    ),
                    "local_p3" to listOf(
                        PostComment("c4", "Toxics Guy", null, "Thank you for not throwing heavy metals in standard landfill!"),
                        PostComment("c5", "Recycle Rookie", null, "Where did you find the bin?"),
                        PostComment("c6", "Sophia Croft", null, "Check the map, I found the E-waste box at Best Buy!")
                    )
                )
            }
            _communityPosts.value = localPosts.value
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun shareToCommunity() {
        val item = _scannedItem.value ?: return
        val profile = _userProfile.value ?: return
        
        val post = CommunityPost(
            userName = profile.name,
            userPhoto = profile.photoUrl,
            itemSorted = item.item,
            category = item.category,
            timestamp = System.currentTimeMillis()
        )
        
        val activeDb = db
        if (isFirebaseHealthy && activeDb != null && profile.uid != "guest_uid_123") {
            viewModelScope.launch {
                try {
                    activeDb.collection("posts").add(post).await()
                } catch (e: Throwable) {
                    e.printStackTrace()
                    injectLocalPost(post)
                }
            }
        } else {
            injectLocalPost(post)
        }
    }

    private fun injectLocalPost(post: CommunityPost) {
        try {
            val uniqueId = "local_${System.currentTimeMillis()}"
            val finalPost = post.copy(id = uniqueId)
            val updated = listOf(finalPost) + localPosts.value
            localPosts.value = updated
            _communityPosts.value = updated
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun addLike(postId: String) {
        val activeDb = db
        if (isFirebaseHealthy && activeDb != null && !postId.startsWith("local_")) {
            viewModelScope.launch {
                try {
                    val docRef = activeDb.collection("posts").document(postId)
                    activeDb.runTransaction { transaction ->
                        val snapshot = transaction.get(docRef)
                        val currentLikes = snapshot.getLong("likes") ?: 0
                        transaction.update(docRef, "likes", currentLikes + 1)
                    }.await()
                } catch (e: Throwable) {
                    e.printStackTrace()
                    incrementLocalLike(postId)
                }
            }
        } else {
            incrementLocalLike(postId)
        }
    }

    private fun incrementLocalLike(postId: String) {
        try {
            val updated = localPosts.value.map {
                if (it.id == postId) it.copy(likes = it.likes + 1) else it
            }
            localPosts.value = updated
            _communityPosts.value = updated
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun loadComments(postId: String) {
        _activeComments.value = emptyList()
        val activeDb = db
        if (isFirebaseHealthy && activeDb != null && !postId.startsWith("local_")) {
            try {
                activeDb.collection("posts").document(postId).collection("comments")
                    .orderBy("timestamp", Query.Direction.ASCENDING)
                    .addSnapshotListener { snapshot, e ->
                        if (e != null || snapshot == null) {
                            loadLocalComments(postId)
                            return@addSnapshotListener
                        }
                        try {
                            val comments = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(PostComment::class.java)?.copy(id = doc.id)
                            }
                            _activeComments.value = comments
                        } catch (err: Throwable) {
                            err.printStackTrace()
                            loadLocalComments(postId)
                        }
                    }
            } catch (e: Throwable) {
                e.printStackTrace()
                loadLocalComments(postId)
            }
        } else {
            loadLocalComments(postId)
        }
    }

    private fun loadLocalComments(postId: String) {
        _activeComments.value = localComments.value[postId] ?: emptyList()
    }

    fun addComment(postId: String, commentText: String) {
        val profile = _userProfile.value ?: return
        if (commentText.isBlank()) return

        val newComment = PostComment(
            authorName = profile.name,
            authorPhoto = profile.photoUrl,
            content = commentText,
            timestamp = System.currentTimeMillis()
        )

        val activeDb = db
        if (isFirebaseHealthy && activeDb != null && !postId.startsWith("local_")) {
            viewModelScope.launch {
                try {
                    val postRef = activeDb.collection("posts").document(postId)
                    postRef.collection("comments").add(newComment).await()
                    
                    activeDb.runTransaction { transaction ->
                        val snapshot = transaction.get(postRef)
                        val currentComments = snapshot.getLong("commentsCount") ?: 0
                        transaction.update(postRef, "commentsCount", currentComments + 1)
                    }.await()
                } catch (e: Throwable) {
                    e.printStackTrace()
                    injectLocalComment(postId, newComment)
                }
            }
        } else {
            injectLocalComment(postId, newComment)
        }
    }

    private fun injectLocalComment(postId: String, comment: PostComment) {
        try {
            val id = "local_c_${System.currentTimeMillis()}"
            val finalComment = comment.copy(id = id)
            
            val currentCommentsList = _activeComments.value + finalComment
            _activeComments.value = currentCommentsList

            val updatedMap = localComments.value.toMutableMap()
            updatedMap[postId] = (localComments.value[postId] ?: emptyList()) + finalComment
            localComments.value = updatedMap

            val updatedPosts = localPosts.value.map {
                if (it.id == postId) it.copy(commentsCount = it.commentsCount + 1) else it
            }
            localPosts.value = updatedPosts
            _communityPosts.value = updatedPosts
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun clearScannedItem() {
        _scannedItem.value = null
    }
}
