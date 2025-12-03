package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Profile
import com.smapp.brinme.data.Review
import com.smapp.brinme.data.User
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class UserViewModel(
    private val userModel: UserModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _userState = MutableStateFlow<UserState>(UserState.Idle)
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    private val _reviewListState = MutableStateFlow(ReviewListState())
    val reviewListState: StateFlow<ReviewListState> = _reviewListState.asStateFlow()

    fun loadReviews(userId: String?) {
        coroutineScope.launch {
            _reviewListState.update { it.copy(isLoading = true, error = null) }
            val targetUserId = userId ?: userModel.getUserId()
            if (targetUserId.isEmpty()) {
                _reviewListState.update { it.copy(isLoading = false, error = "User not found") }
                return@launch
            }

            val userResult = if (userId == null) Result.success(userModel.getUser()) else userModel.getUserById(targetUserId)

            userResult.fold(
                onSuccess = { user ->
                    if (user == null) {
                        _reviewListState.update { it.copy(isLoading = false, error = "User not found") }
                        return@fold
                    }
                    if (user.reviews.isEmpty()) {
                        _reviewListState.update { it.copy(reviews = emptyList(), isLoading = false) }
                        return@fold
                    }

                    val result = userModel.getReviewsByIds(user.reviews)
                    result.fold(
                        onSuccess = { reviews ->
                            _reviewListState.update {
                                it.copy(isLoading = false, reviews = reviews)
                            }
                        },
                        onFailure = { exception ->
                            _reviewListState.update {
                                it.copy(isLoading = false, error = handleException(exception))
                            }
                        }
                    )
                },
                onFailure = { exception ->
                    _reviewListState.update {
                        it.copy(isLoading = false, error = handleException(exception))
                    }
                }
            )
        }
    }

    fun getUser(): User? {
        return userModel.getUser()
    }

    fun updateProfile(
        photo: ByteArray,
        about: String,
        phoneNumber: String,
        country: String,
        birthday: String
    ) {
        if (!validateUpdating(photo, about, phoneNumber, country, birthday)) return

        coroutineScope.launch {
            _userState.value = UserState.Loading

            var photoUrl = getUser()!!.profile.photo
            if (photo.isNotEmpty()) {
                val uploadResult = userModel.uploadProfileImage(data = photo)
                photoUrl = uploadResult.fold(
                    onSuccess = { it },
                    onFailure = {
                        _userState.value = UserState.Error(handleException(it))
                        return@launch
                    }
                )
            }

            val profile = Profile(
                photo = photoUrl,
                about = about,
                phoneNumber = phoneNumber,
                country = country,
                birthday = birthday
            )

            val result = userModel.updateProfile(profile)
            _userState.value = result.fold(
                onSuccess = { UserState.Success(ToastMessage.PROFILE_UPDATED) },
                onFailure = { UserState.Error(handleException(it)) }
            )
        }
    }

    private fun validateUpdating(
        photoUri: ByteArray,
        about: String,
        phoneNumber: String,
        country: String,
        birthday: String
    ): Boolean {
        if (photoUri.contentEquals(ByteArray(0)) && about.isBlank() && phoneNumber.isBlank() && country.isBlank() && birthday.isBlank()) {
            _userState.value = UserState.Error(ToastMessage.NULL_CHANGES)
            return false
        }

        if (about.length > 100) {
            _userState.value = UserState.Error(ToastMessage.ABOUT_TOO_LONG)
            return false
        }

        return true
    }

    fun verifyDocuments(frontImage: ByteArray, backImage: ByteArray) {
        if (!validateUpgrading(1, listOf(frontImage, backImage), null)) return

        coroutineScope.launch {
            _userState.value = UserState.Loading
            val result = runCatching {
                if (!frontImage.contentEquals(ByteArray(0))) {
                    val frontUrl = async { userModel.uploadDocumentImage(frontImage, "id_front") }
                    frontUrl.await().getOrThrow()
                }
                if (!backImage.contentEquals(ByteArray(0))) {
                    val backUrl = async { userModel.uploadDocumentImage(backImage, "id_back") }
                    backUrl.await().getOrThrow()
                }
            }
            _userState.value = result.fold(
                onSuccess = { UserState.Sent(ToastMessage.DOCUMENTS_SENT) },
                onFailure = { UserState.Error(handleException(it)) }
            )
        }
    }

    fun verifyLink(link: String) {
        if (!validateUpgrading(2, emptyList(), link)) return

        coroutineScope.launch {
            _userState.value = UserState.Loading
            val result = userModel.uploadMediaLink(link)
            _userState.value = result.fold(
                onSuccess = { UserState.Sent(ToastMessage.LINK_SENT) },
                onFailure = { UserState.Error(handleException(it)) }
            )
        }
    }

    private fun validateUpgrading(
        verification: Int,
        photos: List<ByteArray>,
        media: String?
    ): Boolean {
        if (verification == 1) {
            if (photos.all { it.contentEquals(ByteArray(0)) }) {
                _userState.value = UserState.Error(ToastMessage.NO_PHOTOS)
                return false
            }

            val MAX_PHOTO_SIZE_BYTES = 5 * 1024 * 1024
            if (photos.any { it.size > MAX_PHOTO_SIZE_BYTES }) {
                _userState.value = UserState.Error(ToastMessage.UPLOAD_LESS_5MB)
                return false
            }
        }

        if (verification == 2) {
            if (media == null) {
                _userState.value = UserState.Error(ToastMessage.NO_LINK)
                return false
            }

            val socialMediaUrlPattern = Regex(
                "^(https?://)?(www\\.)?(instagram\\.com|facebook\\.com|linkedin\\.com)/.*$",
                RegexOption.IGNORE_CASE
            )
            if (!socialMediaUrlPattern.matches(media)) {
                _userState.value = UserState.Error(ToastMessage.INVALID_MEDIA_LINK)
                return false
            }
        }

        return true
    }

    fun resetState() {
        _userState.value = UserState.Idle
    }

    fun clearReviewError() {
        _reviewListState.update { it.copy(error = null) }
    }
}

sealed class UserState {
    object Idle : UserState()
    object Loading : UserState()
    data class Success(val message: String) : UserState()
    data class Sent(val message: String) : UserState()
    data class Error(val message: String) : UserState()
}

data class ReviewListState(
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)