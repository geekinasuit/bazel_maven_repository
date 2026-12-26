#
# Copyright (C) 2020 Square, Inc.
#
# Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
# in compliance with the License. You may obtain a copy of the License at
#
# http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software distributed under the License
# is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
# or implied. See the License for the specific language governing permissions and limitations under
# the License.

# Description:
#   Common utilities to make code a little cleaner.

def _java_executable(ctx):
    java_home = ctx.os.environ.get("JAVA_HOME")
    if java_home != None:
        java = ctx.path(java_home + "/bin/java")
        return java
    elif ctx.which("java") != None:
        return ctx.which("java")
    fail("Cannot obtain java binary")

# Explains a failed run of kramer-resolve.jar when the cause is a Java that cannot load it.
# The version named here is kramer's jvm_target (kramer/BUILD.bazel); change them together.
def _java_hint(java, stderr):
    # What the JVM prints when a class of kramer's own is too new for it. Other code on the same
    # JVM, such as an agent, can need a different version.
    if "java.lang.UnsupportedClassVersionError: kramer/" not in stderr:
        return ""
    return ("\nThe maven repository rules need Java 21 or later, and %s is older. " +
            "Point JAVA_HOME at a newer JDK, or unset it and put a newer java on PATH.") % java

exec = struct(
    java_bin = _java_executable,
    java_hint = _java_hint,
)
