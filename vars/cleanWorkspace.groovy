/*
 * Cleanup leftovers from previous build
 * @see https://git-scm.com/docs/git-clean
 */
def call() {
  sh 'git clean -fdx'
}
