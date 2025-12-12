//function name : pythonServiceNexusDockerDeploy
/*
 * Executes a nexus deploy of artifacts and docker image
 */
def call(args) {
    def script = args.script
    assert(script)

    def nexus_host = ("${env.NEXUS_BASE_URL}" =~ /(.+)\/nexus\/repository\//)[0][1]
    def nexus_registry_url = "${nexus_host}:5000"
    assert(nexus_host)

    docker.withRegistry("${nexus_registry_url}", 'nexus-admin') {

        withCredentials([usernamePassword(credentialsId: 'nexus_upload',
                usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD')]) {

            // Pushing the .whl artifacts inside docker image
            docker.build("${env.PACKAGE_NAME}", "--no-cache --build-arg service='${env.SERVICE_NAME}' --build-arg version=${env.SERVICE_VERSION} --build-arg nexus_username='$USERNAME' --build-arg nexus_pwd='$PASSWORD' --build-arg proxy_url='${env.HTTPS_PROXY_URL}' -f ./Dockerfile_nexus_whl_push .")

            //Pushing the docker image which has service running as gunicorn process
            def customImage = docker.build("${env.PACKAGE_NAME}", "--no-cache --build-arg service='${env.SERVICE_NAME}' --build-arg proxy_url=${env.HTTPS_PROXY_URL} -f ./Dockerfile_nexus_image_push .")
            customImage.push()

        }
    }
}
