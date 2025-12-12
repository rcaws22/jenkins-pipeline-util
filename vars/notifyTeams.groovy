//function name : notifyTeams
//Author : Dakshayini P
//Description: Send Notification to Microsoft teams channel
//parameters:
//1.status - status of the build (Success/ Failure )
//2.message - Build notification message
//3.channelWebbhookUrl - webhook url of the Microsoft teams channel
def call(String status, String message, String channelWebbhookUrl) {
  office365ConnectorSend message: "${message}", status: "${status}", webhookUrl: "${channelWebbhookUrl}"
}
