/*
  To reduce 'checkmarx' false alerts and to otherwise reduce unnecessary bloat,
    preemptively remove folders from node_module whose name is 'test' or 'tests.
  This MUST be invoked BEFORE running tests so that, in the unlikely but unfortunate event
    that dev or runtime dependencies rely on files in these 'test' subfolders
    we'll fail.
 */
def call() {
  sh 'find node_modules -type d \\( -name test -o -name tests \\) -prune | xargs -I{} rm -rf {}'
}
