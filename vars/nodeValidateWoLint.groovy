import groovy.transform.Field

@Field
def COBERTURA_PATH_DEFAULT = 'coverage/cobertura-coverage.xml'

/*
 * Runs the lint script defined in package.json, if any.
 * Then runs the coverage or test script defined in package.json.
 * At least one of scripts.test or scripts.coverage is required.
 *
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 */
def call(args) {
  def script = args.script
  assert script

  def pkg = readJSON file: 'package.json'
  def pkgScripts = pkg.scripts

  if (!pkgScripts) {
    echo 'WARN: package.json missing scripts'
    return
  }
  sh 'COVERAGE=1 NODE_ENV=dev NO_PROXY="*" node node_modules/gulp/bin/gulp'
}
