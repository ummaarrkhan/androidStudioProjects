import java.io.Serializable

data class Task(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var category: String = ""
) : Serializable
