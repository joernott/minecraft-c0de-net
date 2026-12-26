# Prompts

This file collects all prompts used to work on this repository.

## 2026-10-28 – Concept and plan

Version 0.3.0 has arrived on Modrinth.
I want you to start a related project and created the repo minecraft-c0de-net for it. The rules should be identical to the c0de project: Support for the same versions, a patchouli book, dokumentation.

The goal is to create a mod containing a library for c0de named net. That library should contain network related functions and types:
Look at my golang library lra (https://github.com/joernott/lra/blob/master/lra.go) for inspiration.
HTTP_CONNECTION is a struct that holds the necessary base information and for every HTTP method, there is a function to call that returns the raw data, e.g. HTTP_GET, HTTP_PUT etc. There is no need to implement the <VERB>JSON variants though.

Answers to the questions: the library is named c0de_net/net; everyone may send requests without limits, but the requests should be executed on the client, not the server.

## 2026-10-28 – Review of the concept, sprint 1

1: The client of the person running the code should run the request. If I choose to target my home automation to turn off a lamp, I don't want another player to do that.
2: Remove the socks proxies part.
3.a c0de INCLUDE book surrounded by 8 strings. After all, it's about the worldwide web.
After implementing the changes, please push sprint 0 and start with sprint 1

I have created the project on modrinth, too. The modrinth ID for it is P2irzbnD and the modrinth token has been set. in the git secrets for github actions.

## 2026-10-28 – Library c0de_net/http

yes, please push the changes and start sprint 2 as soon as there are green results.

There is one change I'd like to implement. Change the library name to c0de_net/http, as we might add other libraries in this mod for other network related protocols like SMTP, IMAP etc.

## 2026-10-28 – Sprint 3

please go head with sprint 3

## 2026-10-29 – Sprint 4

yes, please

## 2026-10-29 – Logo with a cobweb, sprint 5

The logo is nice, please create an alternative version with the picture, Minecraft uses for a cobweb in an item frame instead of the globe. Then proceed with sprint 5

Please just take the cobweb without the item frame and put it on a black background partially covering the two slashes

Please let the cobweb fill the whole picture, almost covering the slashes is fine with me. And yes, I'd like the cobweb logo to ship with the mod

That picture is fine, thank you

## 2026-11-11 – Documentation sprint for the tutorials of c0de.at

To answer the questions:
T1, T2: The proposals make sense
T3: The proposal makes sense, please add a new sprint in the implementation plans for minecraft-c0de and minecraft-code-net, labeled documentation. Add this as task to these sprints, also add a task to generate the german translation to the existing documentation to these sprints.
T4: Add another step to the documentation sprint of minecraft-c0de to extract every block as a 3d models and use something like https://modelviewer.dev/ here to display the examples as 3d models. Screenshots still make sense though as a fallback and for displaying outputs.
T5: The proposal is fine, maybe also implement a version checker for c0de by checking the latest release version on github for the minecraft-c0de project.
T6: Yes, this should be stated somewhere explicitly.
T7: The proposal makes sense

## 2026-11-11 – Version constants

Add a task to the sprints on c0de and c0de-net to provide a constant C0DE_VERSION respective C0DE_NET_VERSION that will always contain the mod version. That should close the gap. After that, please push the three branches

## 2026-11-11 – Sprint 6

please continue with c0de-net. It also has a PR open from Dependabot, so please integrate it at the beginning of Sprint 6

## 2026-11-11 – Stuck workflow

The workflow is stuck on two tasks, I've tried to cancel it now

## 2026-11-11 – GitHub problems

The CI didn't even initialize the jobs, so it is most likely due to Github problems.

## 2026-11-11 – Releases

yes, please do (VM review and release 0.3.0 of the website, release 0.2.0 of c0de net)

## 2026-11-11 – Release 0.2.0

I have pushed the tag cor c0de-net

## 2026-11-12 – Feedback from the recipes

(No prompt of its own: the recipes of c0de.at (www-c0de sprint 9) found gaps in the handbook; sprint 7.)

## 2026-11-12 – CurseForge

add another task to both c0de and c0de-net: I have created a curseforge account and want to publish the mods on curseforge as well. This should be included into the release process. Please tell me, what I need to provide for you to achieve that.

## 2026-11-12 – CurseForge project IDs

OK c0de has the ID 1800913 and c0de-net has 1800920. Please add them to the stonecutter config. I have also added the secret CURSEFORGE_TOKEN to both repos.

Curseforge reviews only happen, once files are attached to the project. Please add the current release there as well, so that the review process can start.

## 2026-11-12 – CurseForge without the dependency on c0de

The slug seems to be c0de, so please upload without the dependency for now

## 2026-11-13 – Sprint 7

yes, please, then continue with sprint 7 of c0de-net without waiting for my confirmation

## 2026-11-13 – Release 0.3.0

The projects got approved on curseforge. I have added c0de as a default dependency to c0de-net on curseforge and added it as dependency to every released 0.2.0 mod. You can run the 0.3.0 release for c0de-net now and the remaining steps on www-c0de

## 2026-11-13 – Release 0.3.0 is out

the workflows have finished

## 2026-11-15 – The VM is at .103, and a library c0de/security

The VM now got the IP 192.168.178.103. Please update that information in all 3 repos.

I also want to introduce a new library c0de/security indo c0de and a few security features:
- The input functions get an additional "hide" parameter that is false by default. If set to true, only * are shown when typing in a laptop.
- Variables, constants and literals get a "hide" option, that is false by default. If set to true, the value is hidden. This can't be turned off again except for clearing the item with the trashcan button.
- There is a new tag "security: sensitive" that can be attached to variables and constants as well as used in structs. Those elements with that tag will not show their content in the debug information but *** instead.
- Every player gets a vault that is kept in memory while he is online. The vault vanishes, when he logs off.
- The vault stores a new language element "SECRET" that is treated like a constant in the code.
- There is a new library c0de/security with the following functions:
  - SET_SECRET creates or updates  a secret in the vault. A secret has a unique name, a type and a value. On top of that, it has a new boolean value "persistent" which will ensure that the secret is written to a file store. If the player has not opened their persistent vault, this will result in an error. The default value for this is "false".
  - Stored secrets will be managed in a <player-uuid>.kdbx file using the Keepass 4.x file format. Handling that file is done by the hudeany/kdbx library on the client only. The server gets a copy but never has access to the files content. A player has only access to their own secrets.
  - There is a CREATE_VAULT function that creates a keepass store for the player. It has a parameter for the password. If that is empty or not set, the player will be prompted in a GUI dialog to enter a password (+ a verification prompt).
  - There is a function OPEN_VAULT that opens an existing vault. It has a parameter for the password, if none is provided, the player is asked for their password. If no vault exists, an error is thrown.
  - There is a DELETE_SECRET function that removes a secret. If the secret was persistent, it is also deleted from the database. If the secret didn't exist, an error is thrown.

## 2026-11-15 – Sprint 8: c0de 0.6.0

please create a new sprint in both and add the tasks for the necessary changes to those. Then make sure, all changes in c0de show up in c0de.at. Wait with preparing a release there as I want to add a few modifications to c0de-net first.

## 2026-11-15 – Dependabot and the library c0de_net/mail

For c0de-net, please make sure, the open PR from Dependabot is included in the current sprint. Also, I want to add another library named MAIL that implement a SMTP_SERVER data type with all the properties needed to connect to a mail server as well as a SMTP_SEND function implementing an SMTP client.
Another data type would be the IMAP_SERVER and a set of functions that implement an IMAP client:
 - IMAP_CREATE, IMAP_DELETE, IMAP_RENAME, IMAP_LIST, IMAP_STATUS, IMAP_SELECT, IMAP_FETCH, IMAP_SEARCH, IMAP_STORE, IMAP_MOVE and IMAP_EXPUNGE.

## 2026-11-15 – Decisions on the mail library

Regarding the questions in 8.5:
- mail is sent from the client
- please clarify what settings/limits you mean
- passwords are provided as properties with the sensitive tag in the SMTP and IMAP type variables, together with all the other data. The programmer chooses, how he sets those values.
- The folder you used IMAP_SELECT on will be stored in the variable of the IMAP type. It is the job of the programmer to pass it to the following function
- I'd prefer to use existing code like Angus Mail unless it adds an unreasonably large amount of dependencies or inflates the mod size drastically
- For now, mails will be limited to plain text.

Please go ahead with c0de sprint 17 first

## 2026-11-15 – Settings and limits of the mail library

the default values in your  proposal look fine, port 25 should be blocked by default unless explicitly enabled in the config. a timeout of 30s for a connection is long, but depending on the amount of spam checks, this is reasonable.

Please go ahead with release 0.6.1 of c0de

## 2026-11-16 – Working through sprint 8

I pushed 0.6.1 yesterday night.

Please start with the sprint in c0de-net. As I will be off for work for the next 8-9 hours, please complete as many steps as you can without my interaction in the meantime. Once you've done that, please make sure that the www-c0de sprint contains the necessary steps to reflect the changes, both in c0de and c0de-net and has tutorials for the new features

## 2026-11-16 – Rerun of the release of 0.6.1

OK, I triggered the rerun for c0de now.

## 2026-11-16 – Restart of Windows, the check of the binder

1. the vm crashed and a couple of applictions got stuck, including visual studio code because Windows ran out of memory. That might explain  the client GameTest of 1.21.11-fabric crash as well. Before continuing with anything, I will restart the whole Windows system first.
2. Should I start the client in the code-net folder for that?
3. and 4.: I will do that after restarting Windows and running the test for 2

## 2026-11-16 – Release of 0.4.0

All tests were OK. We can do the 0.4.0 release of c0de-net

## 2026-11-16 – The tag of 0.4.0, a security warning of VS Code

the run completed but VSCode froze while displaying a security warning about the gradle-runner.

The tag has been pushed

The warning message is from Language Support for Java and reads "Security Warning! The gradle wrapper 'C:\Users\white\git\minecraft-c0de-net\gradle\wrapper\gradle-wrapper.jar'" [sha256 '621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8'] could be malicious. Should it be trusted?";
It also gave an OutOfMemoryError just now

## 2026-11-17 – c0de 0.6.2 for the development clients

did you deploy the new version of c0de into the minecraft-c0de-net instances?

yes, do both once the release is done

For the future, make sure that the dependency between c0de and c0de-net is a bit more relaxed. Unless some underlying api changes in c0de, that require a redesign of c0de-net, c0de-net should have a dependency to a core version or any later version with the same major version number.

is there any change in c0de that requires a newer c0de-net version to be build than 0.4.0?

## 2026-11-18 – The release is shelved

Let's shelve the c0de-net release until we have something more substantial in it.

## 2026-11-21 – c0de 0.7.0 released

(prompt in minecraft-c0de) The tag has been pushed

push c0de net when the tests pass

## 2026-11-21 – Sprint 19 choices confirmed, c0de paint goes ahead

I confirm the choices you made in c0de sprint 19. As long as there is no content change in c0de-net, don't release a new version. Please go ahead with as many sprints/tasks of c0de-paint as you can

## 2026-12-24 – Optimizing c0de net

(prompt in minecraft-c0de) please implement 22.1 and also run the smoke tests, I fixed the connection speed issue. Then publish 0.7.3 and proceed with optimizing c0de-net and c0de-paint as well

## 2026-12-25 – Pushing sprint 10 and releasing c0de net 0.4.1

yes, push both and release c0de net 0.4.1. Before that, check for library updates, Dependabot pull reqests etc

## 2026-12-26 – The VM is back

the vm crashed due to out of memory issues. I've restarted it

I restarted Windows and the VM is back

merge c0de paint sprint-10 into main. Also, I have started pageant and loaded the ssh key, so you can ssh to push again

## 2026-12-26 – c0de 0.7.4 and a patch release

yes, update c0de net and c0de paint to 0.7.4 and do a patch release of both
