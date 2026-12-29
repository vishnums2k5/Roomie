package com.roomie.app.domain.engine

import com.roomie.app.domain.model.Dealbreakers
import com.roomie.app.domain.model.DrinkingHabit
import com.roomie.app.domain.model.FoodPreference
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.GenderPreference
import com.roomie.app.domain.model.GuestPolicy
import com.roomie.app.domain.model.LifestylePreferences
import com.roomie.app.domain.model.OccupationType
import com.roomie.app.domain.model.PetPreference
import com.roomie.app.domain.model.RenterIntent
import com.roomie.app.domain.model.SleepSchedule
import com.roomie.app.domain.model.SmokingHabit
import com.roomie.app.domain.model.SocialEnergy
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WorkRoutine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompatibilityCalculatorTest {

  private fun sampleUser(
    id: String,
    gender: Gender = Gender.FEMALE,
    city: String = "Kochi",
    localities: List<String> = listOf("Kakkanad (Infopark)"),
    budgetMin: Int = 8000,
    budgetMax: Int = 14000,
    womenOnlyMode: Boolean = false,
    lifestyle: LifestylePreferences = LifestylePreferences(
      foodPref = FoodPreference.NON_VEG,
      nonVegAtHomeAllowed = true,
      smoking = SmokingHabit.NON_SMOKER,
      drinking = DrinkingHabit.SOCIAL,
      sleepSchedule = SleepSchedule.NIGHT_OWL,
      cleanlinessLevel = 4,
      workRoutine = WorkRoutine.HYBRID,
      socialEnergy = SocialEnergy.AMBIVERT,
      guestPolicy = GuestPolicy.WEEKENDS,
      petPref = PetPreference.PET_FRIENDLY,
      preferredRoommateGender = GenderPreference.ANY,
      interests = listOf("Gaming", "Coffee", "Movies"),
    ),
  ) = UserProfile(
    id = id,
    email = "$id@roomie.app",
    fullName = "User $id",
    age = 24,
    gender = gender,
    bio = "Test bio",
    occupationType = OccupationType.WORKING,
    organizationName = "Infopark",
    intent = RenterIntent.LOOKING_FOR_ROOM,
    city = city,
    preferredLocalities = localities,
    budgetMin = budgetMin,
    budgetMax = budgetMax,
    womenOnlyMode = womenOnlyMode,
    lifestyle = lifestyle,
  )

  @Test
  fun identicalProfilesScore100WithGreatMatches() {
    val a = sampleUser("a")
    val b = sampleUser("b")
    val result = CompatibilityCalculator.evaluate(a, b)
    assertTrue(result.passedDealbreakers)
    assertEquals(100, result.score)
    assertTrue(result.greatMatches.isNotEmpty())
    assertTrue(result.headsUpPoints.isEmpty())
    assertEquals(3, result.suggestedIcebreakers.size)
    assertEquals(5, result.pillars.size)
    assertTrue(result.pillars.all { it.score == 100 })
  }

  @Test
  fun oppositeLifestylesScoreLowAndSurfaceHeadsUp() {
    val a = sampleUser(
      id = "a",
      lifestyle = LifestylePreferences(
        foodPref = FoodPreference.PURE_VEG,
        nonVegAtHomeAllowed = false,
        smoking = SmokingHabit.NON_SMOKER,
        drinking = DrinkingHabit.NON_DRINKER,
        sleepSchedule = SleepSchedule.EARLY_BIRD,
        cleanlinessLevel = 5,
        workRoutine = WorkRoutine.OFFICE,
        socialEnergy = SocialEnergy.INTROVERT,
        guestPolicy = GuestPolicy.RARE,
        preferredRoommateGender = GenderPreference.ANY,
      ),
    )
    val b = sampleUser(
      id = "b",
      lifestyle = LifestylePreferences(
        foodPref = FoodPreference.NON_VEG,
        nonVegAtHomeAllowed = true,
        smoking = SmokingHabit.SMOKER,
        drinking = DrinkingHabit.REGULAR,
        sleepSchedule = SleepSchedule.NIGHT_OWL,
        cleanlinessLevel = 1,
        workRoutine = WorkRoutine.NIGHT_SHIFT,
        socialEnergy = SocialEnergy.EXTROVERT,
        guestPolicy = GuestPolicy.ANYTIME,
        preferredRoommateGender = GenderPreference.ANY,
      ),
    )
    val result = CompatibilityCalculator.evaluate(a, b)
    assertTrue(result.passedDealbreakers)
    assertTrue("Expected score < 50, got ${result.score}", result.score < 50)
    assertTrue(result.headsUpPoints.size >= 3)
  }

  @Test
  fun womenOnlySafetyModeBlocksMaleProfileBidirectionally() {
    val woman = sampleUser("w", gender = Gender.FEMALE, womenOnlyMode = true)
    val man = sampleUser("m", gender = Gender.MALE, womenOnlyMode = false)

    val forward = CompatibilityCalculator.evaluate(woman, man)
    val reverse = CompatibilityCalculator.evaluate(man, woman)

    assertFalse(forward.passedDealbreakers)
    assertEquals(0, forward.score)
    assertFalse(reverse.passedDealbreakers)
    assertEquals(0, reverse.score)
  }

  @Test
  fun nonOverlappingBudgetsFailDealbreaker() {
    val a = sampleUser("a", budgetMin = 5000, budgetMax = 8000)
    val b = sampleUser("b", budgetMin = 15000, budgetMax = 22000)
    val result = CompatibilityCalculator.evaluate(a, b)
    assertFalse(result.passedDealbreakers)
    assertEquals(0, result.score)
  }

  @Test
  fun strictNoSmokingEliminatesIndoorSmoker() {
    val a = sampleUser(
      "a",
      lifestyle = LifestylePreferences(
        smoking = SmokingHabit.NON_SMOKER,
        preferredRoommateGender = GenderPreference.ANY,
        dealbreakers = Dealbreakers(strictNoSmoking = true),
      ),
    )
    val b = sampleUser(
      "b",
      lifestyle = LifestylePreferences(
        smoking = SmokingHabit.SMOKER,
        preferredRoommateGender = GenderPreference.ANY,
      ),
    )
    val result = CompatibilityCalculator.evaluate(a, b)
    assertFalse(result.passedDealbreakers)
    assertTrue(result.dealbreakerReasons.any { it.contains("Smoking", ignoreCase = true) })
  }

  @Test
  fun strictPureVegKitchenEliminatesNonVegProfile() {
    val a = sampleUser(
      "a",
      lifestyle = LifestylePreferences(
        foodPref = FoodPreference.PURE_VEG,
        nonVegAtHomeAllowed = false,
        preferredRoommateGender = GenderPreference.ANY,
        dealbreakers = Dealbreakers(strictPureVegKitchen = true),
      ),
    )
    val b = sampleUser(
      "b",
      lifestyle = LifestylePreferences(
        foodPref = FoodPreference.NON_VEG,
        preferredRoommateGender = GenderPreference.ANY,
      ),
    )
    val result = CompatibilityCalculator.evaluate(a, b)
    assertFalse(result.passedDealbreakers)
  }

  @Test
  fun strictNoPetsEliminatesPetOwner() {
    val a = sampleUser(
      "a",
      lifestyle = LifestylePreferences(
        petPref = PetPreference.NO_PETS,
        preferredRoommateGender = GenderPreference.ANY,
        dealbreakers = Dealbreakers(strictNoPets = true),
      ),
    )
    val b = sampleUser(
      "b",
      lifestyle = LifestylePreferences(
        petPref = PetPreference.HAVE_PETS,
        preferredRoommateGender = GenderPreference.ANY,
      ),
    )
    val result = CompatibilityCalculator.evaluate(a, b)
    assertFalse(result.passedDealbreakers)
  }
}
