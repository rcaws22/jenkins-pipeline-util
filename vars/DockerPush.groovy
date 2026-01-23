def call(String image) {
    sh "docker push gcr.io/${PROJECT_ID}/${image}:${TAG}"
}
