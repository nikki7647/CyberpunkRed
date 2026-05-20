# Completion Chime

Whenever you finish your response or complete a task, you MUST run the following command in the background to notify the user that you are done:
`powershell -Command "[console]::beep(600,300); Start-Sleep -Milliseconds 50; [console]::beep(800,300); Start-Sleep -Milliseconds 50; [console]::beep(1000,600)"`

This plays a three-tone ascending chime (low → mid → high) that is easy to recognize and distinct from system sounds.
