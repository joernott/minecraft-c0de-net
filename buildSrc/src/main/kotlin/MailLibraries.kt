import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.TaskProvider

/**
 * The libraries of c0de_net/mail (docs/concept.md#the-library-c0de_netmail): Angus Mail, the implementation of
 * Jakarta Mail, with its dependencies. The mod nodes carry their jars as files in the folder [MAIL_FOLDER] of the mod
 * jar, which the mod loads when a program first uses mail (MailRuntime, task 10.2); the runner jar contains their
 * classes. Keep the versions in line with the dependencies of angus-mail in core/build.gradle.kts.
 */
val mailLibraries = listOf(
    "org.eclipse.angus:angus-mail:2.0.5",
    "jakarta.mail:jakarta.mail-api:2.1.5",
    "org.eclipse.angus:angus-activation:2.0.3",
    "jakarta.activation:jakarta.activation-api:2.1.4",
)

/** The folder of the jars of the mail libraries in the mod jar (MailRuntime.FOLDER). */
const val MAIL_FOLDER = "c0de_net_lib"

/**
 * Registers the task that writes `index.txt`, the list of the jars in [MAIL_FOLDER]: a class loader can't list the
 * files of a folder in a jar.
 */
fun Project.registerMailIndex(): TaskProvider<Task> = tasks.register("mailIndex") {
    val names = mailLibraries.map { library -> library.split(":").let { "${it[1]}-${it[2]}.jar" } }
    val index = layout.buildDirectory.file("generated/mailIndex/index.txt")
    inputs.property("names", names)
    outputs.file(index)
    doLast {
        index.get().asFile.apply {
            parentFile.mkdirs()
            writeText(names.joinToString("\n", postfix = "\n"))
        }
    }
}
