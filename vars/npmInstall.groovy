def call() {
  sshagent(['Rl9_ssh_key']) {
    def npmrcConfig = 'nexusgcp_npmrc_' + getWorkerDc()
    
    withNPM(npmrcConfig: npmrcConfig) {
      sh 'npm cache clean --force'
      if (fileExists("${WORKSPACE}/package-lock.json")) {
        echo 'Found package-lock.json file.'
        sh 'npm ci'
      } else {
        echo 'Did not find package-lock.json file.'
        
        sh 'npm install --no-package-lock'
      }
    }
  }

  nodePruneDependencyTestFolders()
}
