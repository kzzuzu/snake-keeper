import jenkins.model.*
import hudson.security.*

def instance = Jenkins.get()
instance.disableSecurity()
instance.save()
