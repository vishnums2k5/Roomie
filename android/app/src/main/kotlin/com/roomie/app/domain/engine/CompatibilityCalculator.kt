package com.roomie.app.domain.engine

import com.roomie.app.domain.model.CompatibilityPillar
import com.roomie.app.domain.model.CompatibilityResult
import com.roomie.app.domain.model.DrinkingHabit
import com.roomie.app.domain.model.FoodPreference
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.GenderPreference
import com.roomie.app.domain.model.GuestPolicy
import com.roomie.app.domain.model.PetPreference
import com.roomie.app.domain.model.SleepSchedule
import com.roomie.app.domain.model.SmokingHabit
import com.roomie.app.domain.model.SocialEnergy
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WorkRoutine
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Deterministic, transparent 5-pillar flatmate compatibility engine.
 * Weights:
 *  - Sleep & Work Routine: 25%
 *  - Cleanliness & Kitchen: 25%
 *  - Social Energy & Guests: 20%
 *  - Food, Smoking & Drinking: 15%
 *  - Budget, Locality & Interests: 15%
 */
object CompatibilityCalculator {

  fun evaluate(a: UserProfile, b: UserProfile, enforceCityMatch: Boolean = false): CompatibilityResult {
    val dealbreakerReasons = checkDealbreakers(a, b, enforceCityMatch)
    val passed = dealbreakerReasons.isEmpty()

    val great = mutableListOf<String>()
    val discuss = mutableListOf<String>()
    val headsUp = mutableListOf<String>()

    // 1. Sleep & Work Routine (25%)
    val sleepDiff = abs(sleepIndex(a.lifestyle.sleepSchedule) - sleepIndex(b.lifestyle.sleepSchedule))
    val sleepScore = (1.0 - (sleepDiff / 2.5)).coerceIn(0.15, 1.0)
    val routineScore = routineAffinity(a.lifestyle.workRoutine, b.lifestyle.workRoutine)
    val pillarSleepRoutine = (sleepScore * 0.65) + (routineScore * 0.35)

    when {
      a.lifestyle.sleepSchedule == b.lifestyle.sleepSchedule ->
        great += "Matching sleep schedule (${a.lifestyle.sleepSchedule.label})"
      sleepDiff <= 1.0 ->
        discuss += "Sleep schedules: ${a.lifestyle.sleepSchedule.label} vs ${b.lifestyle.sleepSchedule.label}"
      else ->
        headsUp += "Different sleep clocks: ${a.lifestyle.sleepSchedule.label} vs ${b.lifestyle.sleepSchedule.label}"
    }
    if (a.lifestyle.workRoutine == b.lifestyle.workRoutine) {
      great += "Similar daily routine (${a.lifestyle.workRoutine.label})"
    }

    // 2. Cleanliness & Kitchen Boundaries (25%)
    val cleanDiff = abs(a.lifestyle.cleanlinessLevel - b.lifestyle.cleanlinessLevel)
    val cleanScore = (1.0 - (cleanDiff / 4.0)).coerceIn(0.0, 1.0)
    val kitchenCompatible = a.lifestyle.nonVegAtHomeAllowed == b.lifestyle.nonVegAtHomeAllowed ||
      (a.lifestyle.foodPref in setOf(FoodPreference.PURE_VEG, FoodPreference.JAIN) &&
        b.lifestyle.foodPref in setOf(FoodPreference.PURE_VEG, FoodPreference.JAIN))
    val kitchenScore = if (kitchenCompatible) 1.0 else 0.45
    val pillarCleanKitchen = (cleanScore * 0.70) + (kitchenScore * 0.30)

    when {
      cleanDiff <= 1 -> great += "Aligned cleanliness standards (${b.lifestyle.cleanlinessLevel}/5)"
      cleanDiff == 2 -> discuss += "Moderate cleanliness gap (${a.lifestyle.cleanlinessLevel}/5 vs ${b.lifestyle.cleanlinessLevel}/5)"
      else -> headsUp += "Large cleanliness gap (${a.lifestyle.cleanlinessLevel}/5 vs ${b.lifestyle.cleanlinessLevel}/5)"
    }
    if (!kitchenCompatible) {
      headsUp += "Kitchen boundary differs on cooking non-veg at home"
    }

    // 3. Social Energy & Guest Policy (20%)
    val socialDiff = abs(socialIndex(a.lifestyle.socialEnergy) - socialIndex(b.lifestyle.socialEnergy))
    val socialScore = 1.0 - (socialDiff * 0.35)
    val guestDiff = abs(guestIndex(a.lifestyle.guestPolicy) - guestIndex(b.lifestyle.guestPolicy))
    val guestScore = 1.0 - (guestDiff * 0.40)
    val pillarSocialGuests = (socialScore * 0.45) + (guestScore * 0.55)

    when {
      guestDiff == 0 -> great += "Same guest policy (${a.lifestyle.guestPolicy.label})"
      guestDiff == 1 -> discuss += "Guest policy: ${a.lifestyle.guestPolicy.label} vs ${b.lifestyle.guestPolicy.label}"
      else -> headsUp += "Opposite guest expectations (${a.lifestyle.guestPolicy.label} vs ${b.lifestyle.guestPolicy.label})"
    }

    // 4. Food, Smoking & Drinking (15%)
    val foodScore = foodAffinity(a.lifestyle.foodPref, b.lifestyle.foodPref)
    val smokeScore = smokingAffinity(a.lifestyle.smoking, b.lifestyle.smoking)
    val drinkScore = drinkingAffinity(a.lifestyle.drinking, b.lifestyle.drinking)
    val pillarHabits = (foodScore * 0.40) + (smokeScore * 0.35) + (drinkScore * 0.25)

    if (a.lifestyle.smoking == SmokingHabit.NON_SMOKER && b.lifestyle.smoking == SmokingHabit.NON_SMOKER) {
      great += "Both non-smokers"
    } else if (a.lifestyle.smoking != b.lifestyle.smoking) {
      discuss += "Smoking habits: ${a.lifestyle.smoking.label} vs ${b.lifestyle.smoking.label}"
    }
    if (a.lifestyle.foodPref == b.lifestyle.foodPref) {
      great += "Same food preference (${a.lifestyle.foodPref.label})"
    }

    // 5. Budget, Locality & Shared Interests (15%)
    val sharedLocalities = a.preferredLocalities.intersect(b.preferredLocalities.toSet())
    val localityScore = when {
      sharedLocalities.isNotEmpty() -> 1.0
      a.city.equals(b.city, ignoreCase = true) -> 0.55
      else -> 0.1
    }
    val overlapLow = max(a.budgetMin, b.budgetMin)
    val overlapHigh = min(a.budgetMax, b.budgetMax)
    val budgetScore = if (overlapLow <= overlapHigh) {
      val unionSpan = max(1, max(a.budgetMax, b.budgetMax) - min(a.budgetMin, b.budgetMin))
      ((overlapHigh - overlapLow).toDouble() / unionSpan.toDouble()).coerceIn(0.65, 1.0)
    } else {
      0.15
    }
    val sharedInterests = a.lifestyle.interests.intersect(b.lifestyle.interests.toSet())
    val interestScore = if (a.lifestyle.interests.isEmpty() || b.lifestyle.interests.isEmpty()) {
      0.6
    } else {
      (sharedInterests.size.toDouble() / min(3, max(a.lifestyle.interests.size, b.lifestyle.interests.size)).toDouble())
        .coerceIn(0.2, 1.0)
    }
    val pillarPractical = (localityScore * 0.45) + (budgetScore * 0.35) + (interestScore * 0.20)

    if (sharedLocalities.isNotEmpty()) {
      great += "Same preferred area: ${sharedLocalities.first()}"
    }
    if (sharedInterests.isNotEmpty()) {
      great += "Shared interests: ${sharedInterests.take(2).joinToString(", ")}"
    }

    val weightedTotal = (pillarSleepRoutine * 0.25) +
      (pillarCleanKitchen * 0.25) +
      (pillarSocialGuests * 0.20) +
      (pillarHabits * 0.15) +
      (pillarPractical * 0.15)

    val score = (weightedTotal * 100.0).roundToInt().coerceIn(0, 100)
    val icebreakers = buildIcebreakers(a, b, sharedLocalities.firstOrNull(), sharedInterests.firstOrNull(), discuss.firstOrNull())
    val pillars = listOf(
      CompatibilityPillar("Sleep & Routine", (pillarSleepRoutine * 100.0).roundToInt().coerceIn(0, 100)),
      CompatibilityPillar("Cleanliness & Kitchen", (pillarCleanKitchen * 100.0).roundToInt().coerceIn(0, 100)),
      CompatibilityPillar("Social & Guests", (pillarSocialGuests * 100.0).roundToInt().coerceIn(0, 100)),
      CompatibilityPillar("Food & Habits", (pillarHabits * 100.0).roundToInt().coerceIn(0, 100)),
      CompatibilityPillar("Budget & Area", (pillarPractical * 100.0).roundToInt().coerceIn(0, 100)),
    )

    return CompatibilityResult(
      score = if (passed) score else 0,
      passedDealbreakers = passed,
      dealbreakerReasons = dealbreakerReasons,
      greatMatches = great.distinct().take(5),
      discussPoints = discuss.distinct().take(4),
      headsUpPoints = headsUp.distinct().take(4),
      suggestedIcebreakers = icebreakers,
      pillars = pillars,
    )
  }

  private fun checkDealbreakers(a: UserProfile, b: UserProfile, enforceCityMatch: Boolean): List<String> {
    val reasons = mutableListOf<String>()

    if (enforceCityMatch && !a.city.equals(b.city, ignoreCase = true)) {
      reasons += "Different cities (${a.city} vs ${b.city})"
    }

    // Women-Only Safety Mode is strictly bidirectional
    if (a.womenOnlyMode && b.gender != Gender.FEMALE) {
      reasons += "Women-Only safety mode active"
    }
    if (b.womenOnlyMode && a.gender != Gender.FEMALE) {
      reasons += "Candidate has Women-Only safety mode active"
    }

    // Mutual gender preferences
    if (!genderAllowed(a.gender, a.lifestyle.preferredRoommateGender, b.gender)) {
      reasons += "Does not match your roommate gender preference"
    }
    if (!genderAllowed(b.gender, b.lifestyle.preferredRoommateGender, a.gender)) {
      reasons += "Outside candidate's roommate gender preference"
    }

    // Budget overlap
    if (a.lifestyle.dealbreakers.strictBudgetOverlap || b.lifestyle.dealbreakers.strictBudgetOverlap) {
      if (max(a.budgetMin, b.budgetMin) > min(a.budgetMax, b.budgetMax)) {
        reasons += "Monthly budget ranges do not overlap"
      }
    }

    // Strict No Smoking
    if (a.lifestyle.dealbreakers.strictNoSmoking && b.lifestyle.smoking == SmokingHabit.SMOKER) {
      reasons += "Smoking dealbreaker"
    }
    if (b.lifestyle.dealbreakers.strictNoSmoking && a.lifestyle.smoking == SmokingHabit.SMOKER) {
      reasons += "Candidate requires non-smoker"
    }

    // Strict Pure Veg Kitchen
    val vegFoods = setOf(FoodPreference.PURE_VEG, FoodPreference.JAIN)
    if (a.lifestyle.dealbreakers.strictPureVegKitchen && b.lifestyle.foodPref !in vegFoods) {
      reasons += "Pure Veg kitchen dealbreaker"
    }
    if (b.lifestyle.dealbreakers.strictPureVegKitchen && a.lifestyle.foodPref !in vegFoods) {
      reasons += "Candidate requires Pure Veg kitchen"
    }

    // Strict No Pets
    if (a.lifestyle.dealbreakers.strictNoPets && b.lifestyle.petPref == PetPreference.HAVE_PETS) {
      reasons += "No-pets dealbreaker"
    }
    if (b.lifestyle.dealbreakers.strictNoPets && a.lifestyle.petPref == PetPreference.HAVE_PETS) {
      reasons += "Candidate requires no pets"
    }

    return reasons
  }

  private fun genderAllowed(selfGender: Gender, pref: GenderPreference, otherGender: Gender): Boolean = when (pref) {
    GenderPreference.ANY -> true
    GenderPreference.WOMEN_ONLY -> otherGender == Gender.FEMALE
    GenderPreference.MEN_ONLY -> otherGender == Gender.MALE
    GenderPreference.SAME_GENDER -> selfGender == otherGender || selfGender == Gender.PREFER_NOT_TO_SAY
  }

  private fun sleepIndex(s: SleepSchedule): Double = when (s) {
    SleepSchedule.EARLY_BIRD -> 0.0
    SleepSchedule.FLEXIBLE -> 1.0
    SleepSchedule.NIGHT_OWL -> 2.0
    SleepSchedule.SHIFT_WORKER -> 2.5
  }

  private fun routineAffinity(a: WorkRoutine, b: WorkRoutine): Double = when {
    a == b -> 1.0
    (a == WorkRoutine.HYBRID && b in setOf(WorkRoutine.OFFICE, WorkRoutine.WFH)) ||
      (b == WorkRoutine.HYBRID && a in setOf(WorkRoutine.OFFICE, WorkRoutine.WFH)) -> 0.85
    a == WorkRoutine.NIGHT_SHIFT || b == WorkRoutine.NIGHT_SHIFT -> 0.40
    else -> 0.70
  }

  private fun socialIndex(s: SocialEnergy): Int = when (s) {
    SocialEnergy.INTROVERT -> 0
    SocialEnergy.AMBIVERT -> 1
    SocialEnergy.EXTROVERT -> 2
  }

  private fun guestIndex(g: GuestPolicy): Int = when (g) {
    GuestPolicy.RARE -> 0
    GuestPolicy.WEEKENDS -> 1
    GuestPolicy.ANYTIME -> 2
  }

  private fun foodAffinity(a: FoodPreference, b: FoodPreference): Double = when {
    a == b -> 1.0
    a in setOf(FoodPreference.PURE_VEG, FoodPreference.JAIN) && b in setOf(FoodPreference.PURE_VEG, FoodPreference.JAIN) -> 0.90
    a == FoodPreference.EGGETARIAN || b == FoodPreference.EGGETARIAN -> 0.75
    else -> 0.50
  }

  private fun smokingAffinity(a: SmokingHabit, b: SmokingHabit): Double = when {
    a == b -> 1.0
    (a == SmokingHabit.NON_SMOKER && b == SmokingHabit.OUTDOOR_ONLY) ||
      (b == SmokingHabit.NON_SMOKER && a == SmokingHabit.OUTDOOR_ONLY) -> 0.65
    (a == SmokingHabit.OUTDOOR_ONLY && b == SmokingHabit.SMOKER) ||
      (b == SmokingHabit.OUTDOOR_ONLY && a == SmokingHabit.SMOKER) -> 0.75
    else -> 0.20
  }

  private fun drinkingAffinity(a: DrinkingHabit, b: DrinkingHabit): Double = when {
    a == b -> 1.0
    a == DrinkingHabit.SOCIAL || b == DrinkingHabit.SOCIAL -> 0.75
    else -> 0.45
  }

  private fun buildIcebreakers(
    a: UserProfile,
    b: UserProfile,
    sharedArea: String?,
    sharedInterest: String?,
    discussPoint: String?,
  ): List<String> = buildList {
    if (sharedArea != null) {
      add("Hey ${b.firstName}! Saw we're both looking around $sharedArea — when are you planning to move in?")
    } else {
      add("Hey ${b.firstName}! Great compatibility match — what's your ideal flat setup in ${b.city}?")
    }
    if (sharedInterest != null) {
      add("Nice to see another $sharedInterest fan! How do you usually split utilities & maid costs?")
    } else {
      add("How do you prefer splitting monthly electricity, Wi-Fi, and cook/maid expenses?")
    }
    if (discussPoint != null) {
      add("Quick alignment check: $discussPoint — what works best for your weekday schedule?")
    } else {
      add("Would you be up for a quick video intro or a weekend flat visit?")
    }
  }
}
