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

  if (pkgScripts.lint) {
    sh 'npm run lint'
  } else {
    // bad practice but non-fatal
    error('package.json missing scripts.lint')
  }

  if (pkgScripts.coverage) {
    sh 'npm run coverage'
    if (fileExists(COBERTURA_PATH_DEFAULT)) {
      step([$class: 'CoberturaPublisher', coberturaReportFile: COBERTURA_PATH_DEFAULT])
    } else {
      echo "WARN: coverage script was run but ${COBERTURA_PATH_DEFAULT} not found."
    }
  } else if (pkgScripts.test) {
    sh 'npm test'
  } else {
    error('package.json missing script.coverage or scripts.test')
  }
}