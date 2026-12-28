package com.spectrix.spectielview.data

/** Contact types from the registry: Human / AI / Device / Room. */
enum class ContactType { AI, Human, Device, Room }

data class Contact(
    val name: String,
    val type: ContactType,
    val status: String,
    val online: Boolean,
    val chips: List<String>
)

/** The M1 contact list (data lives in data/, AGENTS.md rule 3). */
object Contacts {
    val muse = Contact(
        name = "Muse",
        type = ContactType.AI,
        status = "Available",
        online = true,
        chips = listOf("Voice", "Can see screen")
    )

    val others = listOf(
        Contact("Wife", ContactType.Human, "At home", online = false, chips = listOf("Voice", "Video")),
        Contact("Living Room PC", ContactType.Device, "Windows • Online", online = true, chips = emptyList()),
        Contact("Family Room", ContactType.Room, "2 devices • Shared", online = false, chips = emptyList())
    )
}
