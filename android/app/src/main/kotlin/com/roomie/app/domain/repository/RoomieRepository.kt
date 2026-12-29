package com.roomie.app.domain.repository

import com.roomie.app.domain.model.ChatMessage
import com.roomie.app.domain.model.ExpenseCategory
import com.roomie.app.domain.model.ExpenseSplit
import com.roomie.app.domain.model.FlatGroup
import com.roomie.app.domain.model.MatchRecord
import com.roomie.app.domain.model.MeetupPayload
import com.roomie.app.domain.model.MeetupStatus
import com.roomie.app.domain.model.RoomListing
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.SwipeDirection
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WishlistTargetType
import kotlinx.coroutines.flow.StateFlow

interface RoomieRepository {
  val state: StateFlow<RoomieAppState>

  // Auth & Profile
  suspend fun signInWithEmail(email: String, password: String): Result<UserProfile>
  suspend fun signInDemoAccount(userId: String): Result<UserProfile>
  suspend fun signUp(email: String, password: String, fullName: String): Result<UserProfile>
  suspend fun signOut()
  suspend fun saveProfile(profile: UserProfile)
  suspend fun togglePaused(paused: Boolean)
  suspend fun toggleWomenOnlyMode(enabled: Boolean)
  suspend fun setDarkModeOverride(darkMode: Boolean?)

  // Discovery & Swipes
  suspend fun recordSwipe(targetUserId: String, direction: SwipeDirection, compatibilityScore: Int): MatchRecord?
  suspend fun undoLastPass(targetUserId: String)
  suspend fun toggleWishlist(targetType: WishlistTargetType, targetId: String)

  // Explore Flats & Room Requests
  suspend fun upsertRoom(room: RoomListing)
  suspend fun markRoomFilled(roomId: String)
  suspend fun requestRoom(roomId: String, introNote: String)
  suspend fun acceptRoomRequest(requestId: String, compatibilityScore: Int): MatchRecord?
  suspend fun declineRoomRequest(requestId: String)

  // Matches & Chat
  suspend fun sendTextMessage(matchId: String, body: String): ChatMessage?
  suspend fun sendImageMessage(matchId: String, mediaUrl: String, caption: String): ChatMessage?
  suspend fun sendMeetupCard(matchId: String, meetup: MeetupPayload): ChatMessage?
  suspend fun updateMeetupStatus(messageId: String, status: MeetupStatus)
  suspend fun markMatchRead(matchId: String)
  suspend fun unmatch(matchId: String)

  // Trust & Safety
  suspend fun verifyWorkOrCampusEmail(workEmail: String): Result<String>
  suspend fun submitIdVerification(documentUri: String)
  suspend fun approvePendingIdVerificationForDemo()
  suspend fun saveEmergencyContact(name: String, phone: String)
  suspend fun blockUser(targetUserId: String)
  suspend fun unblockUser(targetUserId: String)
  suspend fun submitReport(targetType: String, targetId: String, reason: String, details: String)

  // Flat Dashboard (Shared-Living Mini-OS)
  suspend fun createFlatGroup(name: String, city: String, locality: String, monthlyRent: Int, invitedUserIds: List<String>): FlatGroup
  suspend fun joinFlatByCode(joinCode: String): Result<FlatGroup>
  suspend fun addExpense(flatId: String, title: String, category: ExpenseCategory, amountInr: Double, paidByUserId: String, splits: List<ExpenseSplit>)
  suspend fun settleAllBetween(flatId: String, fromUserId: String, toUserId: String)
  suspend fun toggleHouseRuleAgreement(ruleId: String)
  suspend fun addHouseRule(flatId: String, title: String, description: String)
  suspend fun toggleMoveInItem(itemId: String)
  suspend fun attachMoveInPhoto(itemId: String, photoUri: String)
  suspend fun resetDemoData()
}
