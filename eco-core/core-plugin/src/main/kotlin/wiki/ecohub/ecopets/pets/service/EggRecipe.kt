package wiki.ecohub.ecopets.pets.service

/** The crafting recipe for a pet's spawn egg. */
class EggRecipe(
    val shape: List<String>,
    val permission: String?,
    val isShapeless: Boolean
)
