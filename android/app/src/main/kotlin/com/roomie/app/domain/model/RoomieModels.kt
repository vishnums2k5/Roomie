package com.roomie.app.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class Gender(val label: String) {
  FEMALE("Female"),
  MALE("Male"),
  NON_BINARY("Non-binary"),
  PREFER_NOT_TO_SAY("Prefer not to say"),
}

@Serializable
enum class OccupationType(val label: String) {
  STUDENT("College Student"),
  WORKING("Working Professional"),
}

@Serializable
enum class RenterIntent(val label: String, val subtitle: String) {
  LOOKING_FOR_ROOM("Looking for a Room", "Move into an existing flat or find a host"),
  HAVE_A_ROOM("Have a Room", "Fill a vacant room in your current flat"),
  TEAM_UP("Team Up", "Match first and hunt for a 2BHK/3BHK together"),
}

@Serializable
enum class FoodPreference(val label: String) {
  PURE_VEG("Pure Veg"),
  JAIN("Jain"),
  EGGETARIAN("Eggetarian"),
  NON_VEG("Non-Veg"),
}

@Serializable
enum class SmokingHabit(val label: String) {
  NON_SMOKER("Non-Smoker"),
  OUTDOOR_ONLY("Outdoor Only"),
  SMOKER("Smoker"),
}

@Serializable
enum class DrinkingHabit(val label: String) {
  NON_DRINKER("Non-Drinker"),
  SOCIAL("Social Drinker"),
  REGULAR("Regular"),
}

@Serializable
enum class SleepSchedule(val label: String) {
  EARLY_BIRD("Early Bird"),
  FLEXIBLE("Flexible"),
  NIGHT_OWL("Night Owl"),
  SHIFT_WORKER("Shift Worker"),
}

@Serializable
enum class WorkRoutine(val label: String) {
  COLLEGE("College"),
  OFFICE("Office"),
  HYBRID("Hybrid"),
  WFH("Full WFH"),
  NIGHT_SHIFT("Night Shift"),
}

@Serializable
enum class SocialEnergy(val label: String) {
  INTROVERT("Introvert"),
  AMBIVERT("Ambivert"),
  EXTROVERT("Extrovert"),
}

@Serializable
enum class GuestPolicy(val label: String) {
  RARE("Rarely"),
  WEEKENDS("Weekends OK"),
  ANYTIME("Anytime OK"),
}

@Serializable
enum class PetPreference(val label: String) {
  HAVE_PETS("Have Pets"),
  PET_FRIENDLY("Pet-Friendly"),
  NO_PETS("No Pets"),
}

@Serializable
enum class GenderPreference(val label: String) {
  SAME_GENDER("Same Gender"),
  WOMEN_ONLY("Women Only"),
  MEN_ONLY("Men Only"),
  ANY("Any Gender"),
}

@Serializable
enum class VerificationStatus(val label: String) {
  NONE("Not Verified"),
  PENDING("Pending Review"),
  VERIFIED("ID Verified"),
  REJECTED("Needs Retry"),
}

@Serializable
enum class SwipeDirection {
  LIKE,
  PASS,
}

@Serializable
enum class MatchSource {
  SWIPE,
  ROOM_REQUEST,
}

@Serializable
enum class MatchStatus {
  ACTIVE,
  UNMATCHED,
}

@Serializable
enum class RoomStatus(val label: String) {
  AVAILABLE("Available"),
  FILLED("Filled"),
}

@Serializable
enum class RoomRequestStatus(val label: String) {
  PENDING("Pending"),
  ACCEPTED("Accepted"),
  DECLINED("Declined"),
}

@Serializable
enum class MessageType {
  TEXT,
  IMAGE,
  MEETUP_CARD,
}

@Serializable
enum class MeetupType(val label: String) {
  PUBLIC_COFFEE("Public Coffee Meet"),
  FLAT_VISIT("In-Person Flat Visit"),
}

@Serializable
enum class MeetupStatus(val label: String) {
  PROPOSED("Proposed"),
  ACCEPTED("Accepted"),
  DECLINED("Declined"),
}

@Serializable
enum class WishlistTargetType {
  PROFILE,
  ROOM,
}

@Serializable
enum class ExpenseCategory(val label: String) {
  RENT("Rent"),
  ELECTRICITY("Electricity"),
  WIFI("Wi-Fi"),
  GROCERIES("Groceries"),
  MAID_COOK("Maid / Cook"),
  WATER("Water"),
  MAINTENANCE("Maintenance"),
  OTHER("Other"),
}

@Immutable
@Serializable
data class PromptAnswer(
  val question: String,
  val answer: String,
)

@Immutable
@Serializable
data class Dealbreakers(
  val strictNoSmoking: Boolean = false,
  val strictPureVegKitchen: Boolean = false,
  val strictNoPets: Boolean = false,
  val strictBudgetOverlap: Boolean = true,
)

@Serializable
data class LifestylePreferences(
  val foodPref: FoodPreference = FoodPreference.NON_VEG,
  val nonVegAtHomeAllowed: Boolean = true,
  val smoking: SmokingHabit = SmokingHabit.NON_SMOKER,
  val drinking: DrinkingHabit = DrinkingHabit.SOCIAL,
  val sleepSchedule: SleepSchedule = SleepSchedule.FLEXIBLE,
  val cleanlinessLevel: Int = 4, // 1..5
  val workRoutine: WorkRoutine = WorkRoutine.HYBRID,
  val socialEnergy: SocialEnergy = SocialEnergy.AMBIVERT,
  val guestPolicy: GuestPolicy = GuestPolicy.WEEKENDS,
  val petPref: PetPreference = PetPreference.PET_FRIENDLY,
  val preferredRoommateGender: GenderPreference = GenderPreference.SAME_GENDER,
  val interests: List<String> = emptyList(),
  val prompts: List<PromptAnswer> = emptyList(),
  val dealbreakers: Dealbreakers = Dealbreakers(),
)

@Serializable
data class UserProfile(
  val id: String,
  val email: String,
  val passwordHash: String = "",
  val fullName: String,
  val age: Int,
  val gender: Gender,
  val bio: String,
  val occupationType: OccupationType,
  val organizationName: String,
  val intent: RenterIntent,
  val city: String,
  val preferredLocalities: List<String>,
  val budgetMin: Int,
  val budgetMax: Int,
  val moveInTimeline: String = "Within 30 days",
  val languages: List<String> = listOf("English"),
  val photoUrls: List<String> = emptyList(),
  val upiId: String = "",
  val isPaused: Boolean = false,
  val womenOnlyMode: Boolean = false,
  val emailVerifiedBadge: Boolean = false,
  val verifiedDomain: String? = null,
  val idVerificationStatus: VerificationStatus = VerificationStatus.NONE,
  val idDocumentUri: String? = null,
  val emergencyContactName: String = "",
  val emergencyContactPhone: String = "",
  val onboardingCompleted: Boolean = true,
  val lifestyle: LifestylePreferences = LifestylePreferences(),
) {
  val firstName: String
    get() = fullName.substringBefore(" ").ifBlank { fullName }

  val isVerified: Boolean
    get() = emailVerifiedBadge || idVerificationStatus == VerificationStatus.VERIFIED

  val verificationLabel: String?
    get() = when {
      idVerificationStatus == VerificationStatus.VERIFIED && emailVerifiedBadge -> "ID + Campus/Work Verified"
      idVerificationStatus == VerificationStatus.VERIFIED -> "ID Verified"
      emailVerifiedBadge && !verifiedDomain.isNullOrBlank() -> "Verified · $verifiedDomain"
      emailVerifiedBadge -> "Verified Campus/Work"
      else -> null
    }
}

@Serializable
data class RoomListing(
  val id: String,
  val hostId: String,
  val title: String,
  val description: String,
  val city: String,
  val locality: String,
  val monthlyRent: Int,
  val securityDeposit: Int,
  val maintenanceMonthly: Int = 0,
  val brokerage: Int = 0,
  val propertyType: String,
  val roomType: String,
  val furnishing: String,
  val availableFrom: String,
  val amenities: List<String>,
  val houseRules: List<String>,
  val photoUrls: List<String>,
  val genderPreference: GenderPreference = GenderPreference.ANY,
  val status: RoomStatus = RoomStatus.AVAILABLE,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class RoomRequest(
  val id: String,
  val roomId: String,
  val seekerId: String,
  val introNote: String,
  val status: RoomRequestStatus = RoomRequestStatus.PENDING,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class SwipeRecord(
  val swiperId: String,
  val targetId: String,
  val direction: SwipeDirection,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class MatchRecord(
  val id: String,
  val userAId: String,
  val userBId: String,
  val source: MatchSource,
  val roomId: String? = null,
  val compatibilityScore: Int,
  val status: MatchStatus = MatchStatus.ACTIVE,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val lastMessageAtMillis: Long = System.currentTimeMillis(),
) {
  fun otherUserId(currentUserId: String): String =
    if (userAId == currentUserId) userBId else userAId
}

@Immutable
@Serializable
data class MeetupPayload(
  val meetupType: MeetupType,
  val dateLabel: String,
  val timeLabel: String,
  val location: String,
  val status: MeetupStatus = MeetupStatus.PROPOSED,
)

@Immutable
@Serializable
data class ChatMessage(
  val id: String,
  val matchId: String,
  val senderId: String,
  val type: MessageType = MessageType.TEXT,
  val body: String,
  val mediaUrl: String? = null,
  val meetup: MeetupPayload? = null,
  val isRead: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class WishlistItem(
  val userId: String,
  val targetType: WishlistTargetType,
  val targetId: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class BlockRecord(
  val blockerId: String,
  val blockedId: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class ReportRecord(
  val id: String,
  val reporterId: String,
  val targetType: String,
  val targetId: String,
  val reason: String,
  val details: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class ExpenseSplit(
  val userId: String,
  val shareInr: Double,
  val isSettled: Boolean = false,
)

@Serializable
data class FlatExpense(
  val id: String,
  val flatId: String,
  val title: String,
  val category: ExpenseCategory,
  val amountInr: Double,
  val paidByUserId: String,
  val splits: List<ExpenseSplit>,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class HouseRuleItem(
  val id: String,
  val flatId: String,
  val title: String,
  val description: String,
  val agreedUserIds: List<String>,
)

@Immutable
@Serializable
data class MoveInItem(
  val id: String,
  val flatId: String,
  val title: String,
  val subtitle: String,
  val isCompleted: Boolean = false,
  val photoUri: String? = null,
  val externalLink: String? = null,
)

@Serializable
data class FlatGroup(
  val id: String,
  val name: String,
  val city: String,
  val locality: String,
  val monthlyRent: Int,
  val joinCode: String,
  val memberIds: List<String>,
  val createdByUserId: String,
)

@Immutable
@Serializable
data class CompatibilityPillar(
  val label: String,
  val score: Int,
)

@Serializable
data class CompatibilityResult(
  val score: Int,
  val passedDealbreakers: Boolean,
  val dealbreakerReasons: List<String> = emptyList(),
  val greatMatches: List<String> = emptyList(),
  val discussPoints: List<String> = emptyList(),
  val headsUpPoints: List<String> = emptyList(),
  val suggestedIcebreakers: List<String> = emptyList(),
  val pillars: List<CompatibilityPillar> = emptyList(),
)

@Immutable
data class DiscoverFilters(
  val city: String? = null,
  val locality: String? = null,
  val maxBudget: Int = 35000,
  val intent: RenterIntent? = null,
  val foodPref: FoodPreference? = null,
  val smoking: SmokingHabit? = null,
  val verifiedOnly: Boolean = false,
  val minCompatibility: Int = 0,
)

data class RoomieAppState(
  val currentUserId: String? = null,
  val users: List<UserProfile> = emptyList(),
  val rooms: List<RoomListing> = emptyList(),
  val roomRequests: List<RoomRequest> = emptyList(),
  val swipes: List<SwipeRecord> = emptyList(),
  val matches: List<MatchRecord> = emptyList(),
  val messages: List<ChatMessage> = emptyList(),
  val wishlists: List<WishlistItem> = emptyList(),
  val blocks: List<BlockRecord> = emptyList(),
  val reports: List<ReportRecord> = emptyList(),
  val flatGroups: List<FlatGroup> = emptyList(),
  val expenses: List<FlatExpense> = emptyList(),
  val houseRules: List<HouseRuleItem> = emptyList(),
  val moveInItems: List<MoveInItem> = emptyList(),
  val darkModeOverride: Boolean? = null,
) {
  val currentUser: UserProfile?
    get() = users.firstOrNull { it.id == currentUserId }
}

object RoomieCatalog {
  val cities = listOf("Kochi", "Bengaluru", "Chennai", "Hyderabad")

  val localitiesByCity: Map<String, List<String>> = mapOf(
    "Kochi" to listOf("Kakkanad (Infopark)", "Edappally", "Kaloor", "Palarivattom", "Aluva", "Vyttila"),
    "Bengaluru" to listOf("Koramangala", "HSR Layout", "Indiranagar", "Whitefield", "Bellandur", "Electronic City"),
    "Chennai" to listOf("OMR (Thoraipakkam)", "Velachery", "Guindy", "Adyar", "Perungudi", "Anna Nagar"),
    "Hyderabad" to listOf("Gachibowli", "Madhapur", "Kondapur", "HITEC City", "Jubilee Hills", "Kukatpally"),
  )

  val interestOptions = listOf(
    "Gaming", "Fitness", "Cooking", "Tech & Startups", "Cricket", "Football",
    "Movies", "Reading", "Music", "Travel", "Yoga", "Photography", "Badminton", "Coffee",
  )

  val promptQuestions = listOf(
    "My #1 house rule is...",
    "My ideal Sunday morning at home looks like...",
    "The best thing about living with me is...",
    "My biggest flatmate pet peeve is...",
    "You'll usually find me in the flat...",
  )

  val roomAmenities = listOf(
    "Wi-Fi", "AC", "Washing Machine", "Fridge", "Power Backup",
    "Attached Bath", "Balcony", "Parking", "Lift", "Maid & Cook", "Gym", "Gated Society",
  )

  val reportReasons = listOf(
    "Suspected Broker / Agent",
    "Scam / Asked for Advance Token",
    "Fake Profile or Stolen Photos",
    "Harassment or Inappropriate Behavior",
    "Incorrect Rent or Listing Details",
  )

  val policeVerificationLinks: Map<String, String> = mapOf(
    "Kochi" to "https://thuna.keralapolice.gov.in/",
    "Bengaluru" to "https://ksp.karnataka.gov.in/",
    "Chennai" to "https://eservices.tnpolice.gov.in/",
    "Hyderabad" to "https://www.tspolice.gov.in/",
  )
}
