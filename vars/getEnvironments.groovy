/*
 * Copyright 2020 Google LLC. This software is provided as-is, without warranty or 
 * representation for any use or purpose. Your use of it is subject to your 
 * agreement with Google.
 *
 * Get list of all environments
 */
def call() {
  mdata = metadata()
  return mdata['environments']
}
