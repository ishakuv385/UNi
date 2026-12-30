package com.example.ui.state

import androidx.lifecycle.ViewModel
import com.example.data.AppEntryState
import com.example.data.CampusEvent
import com.example.data.CampusStory
import com.example.data.Community
import com.example.data.Conversation
import com.example.data.DatingProfile
import com.example.data.InterestCategory
import com.example.data.Post
import com.example.data.PostType
import com.example.data.PrivacyPreferences
import com.example.data.SafetyReport
import com.example.data.StreakChallenge
import com.example.data.Student
import com.example.data.StudyGroup
import com.example.data.TutorProfile
import com.example.data.UniNotification
import com.example.data.UniRepository
import com.example.data.University
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UniViewModel(
    val repository: UniRepository = UniRepository(),
) : ViewModel() {

    private val _entryState = MutableStateFlow(AppEntryState.ONBOARDING)
    val entryState: StateFlow<AppEntryState> = _entryState.asStateFlow()

    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _matchedDatingProfile = MutableStateFlow<DatingProfile?>(null)
    val matchedDatingProfile: StateFlow<DatingProfile?> = _matchedDatingProfile.asStateFlow()

    private val _activeReportTarget = MutableStateFlow<String?>(null)
    val activeReportTarget: StateFlow<String?> = _activeReportTarget.asStateFlow()

    // Reactive repository streams
    val currentUser: StateFlow<Student> = repository.currentUser
    val students: StateFlow<List<Student>> = repository.students
    val stories: StateFlow<List<CampusStory>> = repository.stories
    val posts: StateFlow<List<Post>> = repository.posts
    val communities: StateFlow<List<Community>> = repository.communities
    val conversations: StateFlow<List<Conversation>> = repository.conversations
    val datingProfiles: StateFlow<List<DatingProfile>> = repository.datingProfiles
    val tutors: StateFlow<List<TutorProfile>> = repository.tutors
    val studyGroups: StateFlow<List<StudyGroup>> = repository.studyGroups
    val events: StateFlow<List<CampusEvent>> = repository.events
    val notifications: StateFlow<List<UniNotification>> = repository.notifications
    val streakCount: StateFlow<Int> = repository.streakCount
    val streakChallenges: StateFlow<List<StreakChallenge>> = repository.streakChallenges
    val blockedUserIds: StateFlow<Set<String>> = repository.blockedUserIds
    val reports: StateFlow<List<SafetyReport>> = repository.reports
    val privacyPrefs: StateFlow<PrivacyPreferences> = repository.privacyPrefs

    val universities: List<University> = repository.universities
    val interestCategories: List<InterestCategory> = repository.interestCategories
    val faculties: List<String> = repository.faculties
    val academicLevels: List<String> = repository.academicLevels
    val trendingTopics: List<String> = repository.trendingTopics
    val announcements = repository.announcements

    fun completeOnboarding() {
        _entryState.value = AppEntryState.AUTHENTICATED
    }

    fun signOut() {
        _entryState.value = AppEntryState.ONBOARDING
    }

    fun toggleDarkMode() {
        _darkMode.update { !it }
    }

    fun showToast(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearToast() {
        _snackbarMessage.value = null
    }

    fun openReportSheet(targetName: String) {
        _activeReportTarget.value = targetName
    }

    fun dismissReportSheet() {
        _activeReportTarget.value = null
    }

    fun submitReport(targetName: String, reason: String) {
        repository.submitReport(targetName, reason)
        _activeReportTarget.value = null
        showToast("Report submitted. Our campus safety team will review it.")
    }

    fun blockUser(student: Student) {
        repository.blockUser(student.id)
        showToast("${student.displayName} blocked")
    }

    fun unblockUser(studentId: String) {
        repository.unblockUser(studentId)
        showToast("User unblocked")
    }

    fun updateProfile(
        displayName: String? = null,
        username: String? = null,
        bio: String? = null,
        university: University? = null,
        faculty: String? = null,
        department: String? = null,
        academicLevel: String? = null,
        interests: List<String>? = null,
        isVerified: Boolean? = null,
    ) {
        repository.updateProfile(
            displayName = displayName,
            username = username,
            bio = bio,
            university = university,
            faculty = faculty,
            department = department,
            academicLevel = academicLevel,
            interests = interests,
            isVerified = isVerified,
        )
    }

    fun toggleLikePost(postId: String) = repository.toggleLikePost(postId)
    fun toggleRepost(postId: String) {
        repository.toggleRepost(postId)
        showToast("Shared to your campus profile")
    }
    fun toggleSavePost(postId: String) {
        repository.toggleSavePost(postId)
        showToast("Updated saved posts")
    }
    fun votePoll(postId: String, optionId: String) = repository.votePoll(postId, optionId)
    fun addComment(postId: String, text: String) {
        repository.addComment(postId, text)
        showToast("Comment posted")
    }

    fun createPost(
        type: PostType,
        content: String,
        tags: List<String>,
        audience: String,
        pollOptionTexts: List<String>,
        customImageUri: String?,
        communityId: String? = null,
        communityName: String? = null,
    ) {
        repository.createPost(type, content, tags, audience, pollOptionTexts, customImageUri, communityId, communityName)
        showToast("Published to $audience")
    }

    fun markStorySeen(storyId: String) = repository.markStorySeen(storyId)
    fun toggleFollowStudent(studentId: String) = repository.toggleFollowStudent(studentId)
    fun toggleJoinCommunity(communityId: String) = repository.toggleJoinCommunity(communityId)
    fun createCommunity(name: String, category: String, description: String, isPrivate: Boolean, tags: List<String>) {
        repository.createCommunity(name, category, description, isPrivate, tags)
        showToast("Created $name")
    }

    fun startChatWith(peer: Student, isDating: Boolean = false): String =
        repository.ensureConversationWith(peer, isDating)

    fun sendMessage(conversationId: String, text: String, imageUri: String? = null) =
        repository.sendMessage(conversationId, text, imageUri)

    fun reactToMessage(conversationId: String, messageId: String, emoji: String) =
        repository.reactToMessage(conversationId, messageId, emoji)

    fun acceptMessageRequest(conversationId: String) {
        repository.acceptMessageRequest(conversationId)
        showToast("Message request accepted")
    }

    fun declineMessageRequest(conversationId: String) {
        repository.declineMessageRequest(conversationId)
        showToast("Message request declined")
    }

    fun markConversationRead(conversationId: String) = repository.markConversationRead(conversationId)

    fun likeDatingProfile(profileId: String, isSecretCrush: Boolean = false) {
        val match = repository.likeDatingProfile(profileId, isSecretCrush)
        if (match != null) {
            _matchedDatingProfile.value = match
        } else {
            showToast(if (isSecretCrush) "Secret Crush sent privately" else "Liked profile")
        }
    }

    fun passDatingProfile(profileId: String) = repository.passDatingProfile(profileId)
    fun dismissMatchDialog() {
        _matchedDatingProfile.value = null
    }

    fun toggleJoinStudyGroup(groupId: String) {
        repository.toggleJoinStudyGroup(groupId)
        showToast("Updated study group membership")
    }

    fun toggleEventAttending(eventId: String) = repository.toggleEventAttending(eventId)
    fun toggleEventSaved(eventId: String) = repository.toggleEventSaved(eventId)
    fun createEvent(title: String, dateLabel: String, timeLabel: String, location: String, category: String, description: String) {
        repository.createEvent(title, dateLabel, timeLabel, location, category, description)
        showToast("Campus event published")
    }

    fun markAllNotificationsRead() {
        repository.markAllNotificationsRead()
        showToast("All caught up!")
    }

    fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences) = repository.updatePrivacy(transform)

    fun findStudentById(id: String): Student? {
        if (id == currentUser.value.id) return currentUser.value
        return students.value.find { it.id == id }
    }
}
