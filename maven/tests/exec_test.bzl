load(":testing.bzl", "asserts", "test_suite")
load("//maven:exec.bzl", "exec")

def java_too_old_is_explained_test(env):
    stderr = "Error: LinkageError occurred while loading main class kramer.KramerKt\n\tjava.lang.UnsupportedClassVersionError: kramer/KramerKt has been compiled by a more recent version"
    hint = exec.java_hint("/opt/jdk17/bin/java", stderr)
    asserts.true(env, "Java 21 or later" in hint, "Hint should name the required version: <%s>" % hint)
    asserts.true(env, "/opt/jdk17/bin/java" in hint, "Hint should name the java that ran: <%s>" % hint)
    asserts.true(env, "JAVA_HOME" in hint, "Hint should say what to change: <%s>" % hint)

def other_failures_get_no_hint_test(env):
    asserts.equals(env, "", exec.java_hint("/opt/jdk21/bin/java", "Could not resolve artifact"))
    asserts.equals(env, "", exec.java_hint("/opt/jdk21/bin/java", ""))
    asserts.equals(env, "", exec.java_hint(
        "/opt/jdk21/bin/java",
        "Error: path \"/tmp/java.lang.UnsupportedClassVersionError:s.json\" does not exist.",
    ))

    # Something else built for a newer Java, such as an agent, is not kramer's requirement.
    asserts.equals(env, "", exec.java_hint(
        "/opt/jdk21/bin/java",
        "java.lang.UnsupportedClassVersionError: Agent has been compiled by a more recent version",
    ))

TESTS = [
    java_too_old_is_explained_test,
    other_failures_get_no_hint_test,
]

# Roll-up function.
def suite():
    return test_suite("exec", tests = TESTS)
