
## Introduction
This privacy policy covers the use of the 'URL Shield' (https://github.com/vnjvibhash/URL-Shield) Android application.

It may not be applicable to other software produced or released by vnjvibhash (https://github.com/vnjvibhash).

URL Shield when running does not collect any statistics, personal information, or analytics from its users, other than Android operating system built-in mechanisms that are present for all mobile applications.

URL Shield does not contain any advertising SDK, nor tracker of the user or their device.

Cookies are not stored at any point. VirusTotal and Unshorten authentication credentials can be stored optionally on the user's local device upon the user's explicit request. Developer does not have access to any such information.

URL Shield has the ability, at the user's request, to retrieve the URLs passing through the app by relying on the logging module. This is done without storing any identifiable user information; the data is only stored locally on the user's device.

All external interactions require user action (pressing a button) unless explicitly configured to automatically do so, which is always disabled by default.

## Third party cloud service dependencies

Note that URL Shield:

* Relies on the ClearURLs Database (https://docs.clearurls.xyz/latest/specs/rules/) to retrieve information required for the operation of the URL Cleaner module, only if the user accepts it explicitly. Used directly on the user's device. For this purpose only, processed without sending any data related to the user, their device or their use of these;
* Allows online URL scanning, upon user activation, relying on the VirusTotal cloud service. VirusTotal user credentials (API key) are stored locally on the user's device and are only used for authentication with the official endpoints. Optionally, this service may store user information and data allowing identification; please refer to VirusTotal's privacy policy (https://support.virustotal.com/hc/en-us/articles/115002168385-Privacy-Policy) for details on how they handle user data.
* Allows online URL unshortening, upon user activation, relying on the unshorten.me cloud service. Unshorten user credentials (API token) are optional and stored locally. Optionally, this service may store user information and data allowing identification; please refer to unshorten.me's terms/privacy policy (https://unshorten.me/privacy-policy) for details on how they handle user data.
* Allows forwarding URLs to a user-configured endpoint via the Webhook module, only when explicitly configured and triggered by the user.

## Android permissions requested by the application
Note that the URL Shield application requires the following Android platform permissions:

* "network" (`INTERNET`) Android permission in order to perform status retrieval, Hosts list downloads, VirusTotal scans, Unshorten lookups, Webhook requests, or updating the ClearURLs database. Only at the explicit request of the user or automatically if explicitly configured to do so, which is always disabled by default.
