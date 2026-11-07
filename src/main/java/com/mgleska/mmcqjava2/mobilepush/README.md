## Demo module _MobilePush_

The purpose of this module is to **show how to use scheduler** to asynchronously handle bulks of requests passed synchronously by other modules.

Following the Open Host approach, the module provides a SendPush action (with its ParamDto), which accepts a request to send a push message.

The request is registered in the database.

A periodic task, run every 3 seconds, selects from the database table push messages ready for dispatch, in batch of 3 messages.\
The task runs asynchronously. This means that the next (new) task is launched regardless of whether the previous task has completed.\
Secure (concurrent) access to data by concurrently running tasks is ensured by using the SQL statement "SELECT FOR UPDATE SKIP LOCKED" and transactions.

Fake service provider reports error for 25% of delivery attempts.

After an unsuccessful delivery attempt, the message retry counter is decreased. A maximum of five attempts are made to send the push message.
