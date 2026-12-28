TARGET=/product/media/audio/ui/InCallNotification.ogg

ui_print "- Call beep fix (flourite), test version 2"
if [ "$BOOTMODE" = true ]; then
  [ -f "$TARGET" ] || abort "! This ROM has no in-call beep file, so the module cannot help here."
  if [ "$(settings get secure in_call_notification_enabled 2>/dev/null)" = "0" ]; then
    ui_print "! The in-call beep is turned off on this phone."
    ui_print "! Turn it on for the test:"
    ui_print "  settings put secure in_call_notification_enabled 1"
  fi
fi
ui_print "- Restart the phone to use it"
