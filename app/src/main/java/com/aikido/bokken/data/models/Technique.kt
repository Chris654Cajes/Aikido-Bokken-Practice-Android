package com.aikido.bokken.data.models

enum class TechniqueCategory(val displayName: String, val icon: String) {
    SUBURI("Bokken Suburi", "⚔"),
    AWASE("Partner Practice", "🤝"),
    TORI("Tori Techniques", "🥋"),
    HAPPO("Happo Giri", "🔄")
}

data class Technique(
    val id: String,
    val name: String,
    val japaneseName: String,
    val category: TechniqueCategory,
    val number: Int = 0,
    val description: String,
    val keyPoints: List<String>,
    val difficulty: Int = 1
)

data class PoseResult(
    val landmarks: Map<String, LandmarkPoint>,
    val isValid: Boolean,
    val confidenceScore: Float,
    val detectedPhase: String = "",
    val feedbackMessage: String = "",
    val isCorrectForm: Boolean = false
)

data class LandmarkPoint(val x: Float, val y: Float, val z: Float, val inFrameLikelihood: Float)

object TechniqueRepository {
    val allTechniques: List<Technique> = listOf(
        Technique("suburi_1","Ichi-No Suburi","一の素振り", TechniqueCategory.SUBURI, 1,
            "Vertical downward cut (shomenuchi) from overhead. Foundation of all bokken technique.",
            listOf("Raise bokken overhead with both hands","Cut straight down the center line","Extend ki through the tip","Feet shoulder-width, left foot slightly back","Light grip with last three fingers"), 1),
        Technique("suburi_2","Ni-No Suburi","二の素振り", TechniqueCategory.SUBURI, 2,
            "Step back into high stance (jodan-no-kamae) and cut.",
            listOf("Step back as sword rises to jodan","Jodan: sword held high above head","Step forward as you cut down","Maintain stable hips throughout","Eyes forward, not following the sword"), 2),
        Technique("suburi_3","San-No Suburi","三の素振り", TechniqueCategory.SUBURI, 3,
            "Step back into side stance (waki-gamae) and cut.",
            listOf("Step back into waki-gamae","Sword held to the side, tip pointing back","Pivot hips as you transition","Strike targets the side of the head","Keep left hand anchored as pivot"), 2),
        Technique("suburi_4","Yon-No Suburi","四の素振り", TechniqueCategory.SUBURI, 4,
            "Step forward and cut. Coordinates forward movement with downward strike.",
            listOf("Begin in chudan-no-kamae","Step forward with left then right foot","Cut simultaneously with the step","Hips drive the cut, arms follow","End in stable front stance"), 2),
        Technique("suburi_5","Go-No Suburi","五の素振り", TechniqueCategory.SUBURI, 5,
            "Step forward with guard, then 70-degree downward cut.",
            listOf("Step forward into guard position","Pause briefly to align","Execute 70-degree angled downward cut","The angle disrupts blocking","Return to center after the cut"), 3),
        Technique("suburi_6","Roku-No Suburi","六の素振り", TechniqueCategory.SUBURI, 6,
            "Step forward, cut, and thrust.",
            listOf("Step forward and execute downward cut","Transition immediately to forward thrust","Thrust targets solar plexus/throat","Both hands drive the thrust","Maintain shoulder alignment throughout"), 3),
        Technique("suburi_7","Shichi-No Suburi","七の素振り", TechniqueCategory.SUBURI, 7,
            "Step forward with guard, diagonal cut, and thrust.",
            listOf("Step forward into guard (kamae)","Execute diagonal kesagiri cut","Immediately follow with thrust","Three-beat: step — cut — thrust","Each movement flows without stopping"), 4),
        Technique("awase_1","Bokken Awase","木剣合わせ", TechniqueCategory.AWASE, 0,
            "Blending exercises for sword interaction. Seven variations.",
            listOf("Blend 30 degrees off the line of attack","Redirect, do not block directly","Maintain contact with partner's sword","Move as a unified body","Timing: move as attack begins"), 3),
        Technique("awase_yokomen_left","Left Yokomen Awase","左横面合わせ", TechniqueCategory.AWASE, 0,
            "Side-strike practice targeting the left side of the head.",
            listOf("Attacker strikes left yokomen","Defender angles off the line","Counter-strike as you blend","Keep sword tip aligned in kamae","Left hand anchors; right guides"), 3),
        Technique("awase_yokomen_right","Right Yokomen Awase","右横面合わせ", TechniqueCategory.AWASE, 0,
            "Side-strike practice targeting the right side of the head.",
            listOf("Attacker strikes right yokomen","Step off to the right and blend","Sword intercepts at 30-degree angle","Body turns as a unit","Return to chudan after blend"), 3),
        Technique("happo_giri","Happo Giri","八方斬り", TechniqueCategory.HAPPO, 0,
            "Eight-direction cutting practice (shiho happo giri).",
            listOf("Eight cuts: front, right, left, back, four diagonals","Pivot the body, don't shuffle","Same cutting quality in all directions","Center remains stable","Builds spatial awareness and ki extension"), 4),
        Technique("tori_kaitennage","Kaiten-nage","回転投げ", TechniqueCategory.TORI, 0,
            "Rotary throw from shomenuchi attack.",
            listOf("Blend with the cut as it descends","Capture sword arm at wrist and elbow","Rotate arm in a large circle","Extend forward and down to complete","Keep your center low through the throw"), 3),
        Technique("tori_shihonage","Shiho-nage","四方投げ", TechniqueCategory.TORI, 0,
            "Four-direction throw from shomenuchi.",
            listOf("Take the sword hand as it strikes","Blend by stepping off the line","Raise the arm and cut down behind uke","Four possible directions","Keep sword tip pointing up as you cut down"), 3),
        Technique("tori_kotegaeshi","Kotegaeshi","小手返し", TechniqueCategory.TORI, 0,
            "Wrist reversal throw.",
            listOf("Capture the sword hand at the fingers","Step offline (tenkan)","Rotate the wrist outward","Extend your arm forward to project","Control uke to the ground"), 3)
    )

    fun getByCategory(category: TechniqueCategory) = allTechniques.filter { it.category == category }
    fun getById(id: String) = allTechniques.find { it.id == id }
    val categories get() = TechniqueCategory.values().filter { cat -> allTechniques.any { it.category == cat } }
}
