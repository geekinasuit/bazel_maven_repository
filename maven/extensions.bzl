# Description:
#   Bzlmod module extensions for repositories the rules themselves depend on.
#
#   There is deliberately no extension for maven_repository_specification(): consumers call it from
#   an extension of their own, so that labels in the generated repositories resolve against the
#   consumer's repository mapping. See README.md.
load(":jetifier.bzl", "jetifier_init")

def _jetifier_impl(_module_ctx):
    jetifier_init()

jetifier = module_extension(implementation = _jetifier_impl)
