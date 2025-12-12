def call(args) {
 def script = args.script
  assert(script)
 def iqscanPatterns = env.iqscanPatterns
 def iqapp = env.iqapp
 def iqModuleExcludes = env.iqModuleExcludes
 
 def iqa = []
 def iqe = []
 
 if(iqscanPatterns) {
  def str = iqscanPatterns.split(',')
  println(iqscanPatterns)
  
 for(int i = 0;i<str.size();i++) {
   def iqscn = [:]
   
 iqscn['scanPattern'] = str[i]
   println(iqscn)
     iqa.add(iqscn)
  }
 }
 if(iqModuleExcludes) {
  def ste = iqModuleExcludes.split(',')
  println(iqModuleExcludes)
 
 
 for(int i = 0;i<ste.size();i++) {
   def iqexc = [:]
   
 iqexc['moduleExclude'] = ste[i]
   println(iqexc)
     iqe.add(iqexc)
  }
 }

  try {
      
      
      def policyEvaluation = nexusPolicyEvaluation  iqApplication: iqapp,iqScanPatterns: iqa, iqModuleExcludes: iqe, iqInstanceId: 'nexusiq', iqStage: 'build'
    println policyEvaluation.getClass() 
  } catch(Exception ex) {
         echo "Build Failed...."
     throw ex
     result = false
  }
}


