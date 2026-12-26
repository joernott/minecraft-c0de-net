# Changelog

All notable changes of c0de net. The section of a version is also its changelog on Modrinth.

## 0.4.2

Built and tested against c0de 0.7.4. It still requires c0de 0.6.1 or later.

- Built against c0de 0.7.4, which updates the libraries of its vault; nothing changes in what the mod does.

## 0.4.1

Less memory, for c0de 0.6.1 and newer, built against c0de 0.7.3.

- **Memory**: the mail libraries (Angus Mail and Jakarta Mail) are loaded when a program first uses `c0de_net/mail`, not when the game starts. On a NeoForge server c0de net now takes about 0.5 MB instead of about 3 MB of memory.
- **No lookup of the computer's name**: sending mail no longer looks up the name of the player's computer, which took more than a second on some systems and told the mail server that name. The Message-ID of a mail ends with the domain of the sender, and the client greets the mail server as `[127.0.0.1]`.
- **c0de 0.6.1** or newer is still required.

## 0.4.0

Mail, and the handbook as a binder of c0de, for c0de 0.6.1.

- **c0de_net/mail**: a new library that sends mail over SMTP and reads and manages mailboxes over IMAP. `INCLUDE c0de_net/mail` and call SMTP_SEND, IMAP_LIST, IMAP_CREATE, IMAP_DELETE, IMAP_RENAME, IMAP_STATUS, IMAP_SELECT, IMAP_SEARCH, IMAP_FETCH, IMAP_STORE, IMAP_MOVE or IMAP_EXPUNGE. Mail is plain text.
- **SMTP_SERVER and IMAP_SERVER**: structs with the server, port, security (TLS, STARTTLS or none), user name, password, timeout and SSL settings. The password is sensitive: the debugging tool shows `***`. IMAP_SELECT stores the selected folder in the IMAP_SERVER variable. MAIL and MAILBOX hold messages and the status of folders.
- **Mail on the client**: like HTTP requests, the game of the player who runs the program connects to the mail server. Players switch mail off with `allowMail=false`, servers with `enableMail=false`.
- **Limits**: the server limits the size of messages (64 KiB), recipients (20), messages per player and minute (10), and what IMAP_FETCH and IMAP_SEARCH read (1 MiB, 100 messages). Port 25 is blocked unless `allowPort25` is set.
- **Errors**: MAIL_DISABLED, AUTHENTICATION_FAILED, MAIL_REJECTED and MAIL_LIMIT, as constants of `c0de_net/mail` with the other errors it raises.
- **Program runner**: the runner library brings c0de_net/mail too, with Angus Mail inside.
- **Handbook**: the handbook is one of the binders of c0de's handbooks, with a teal label, in English and German. Patchouli is no longer used.
- **c0de 0.6.1** or newer is required.

## 0.3.0

Answers to the questions of the recipes on c0de.at, for c0de 0.5.0.

- **Error constants**: `c0de_net/http/HTTP_STATUS`, `c0de_net/http/CLIENT_UNAVAILABLE`, `c0de_net/http/REQUESTS_DISABLED`, `c0de_net/http/REQUEST_FAILED`, `c0de_net/http/REQUEST_TIMEOUT` and `c0de_net/http/RESPONSE_TOO_LARGE` hold the codes of the errors, so programs compare `problem.code` with a name instead of a number. They come with `INCLUDE c0de_net/http`.
- **Handbook**: the endpoint is used as it is and not encoded; an endpoint with a space raises INVALID_ARGUMENT, and the handbook shows how to encode spaces. The examples build their JSON with TO_JSON of c0de/strings.
- **CurseForge**: c0de net is also published on CurseForge.
- **c0de 0.5.0** or newer is required.

## 0.2.0

Documentation and tests, for c0de 0.4.0.

- **C0DE_NET_VERSION**: a built-in constant with the version of c0de net, which every program can read.
- **German**: the handbook is translated into German, and the Patchouli book shows it in German when the game is set to German.
- **Program runner**: `c0de-net-runner-<version>.jar`, attached to the GitHub release, brings c0de_net/http to the program runner of c0de, which runs programs without Minecraft.
- **c0de 0.4.0** or newer is required.

## 0.1.0

The first alpha of c0de net, for c0de 0.3.0 on Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2 and 26.3, each for Fabric and NeoForge.

- **c0de_net/http**: a new c0de library for HTTP requests. `INCLUDE c0de_net/http` and call HTTP_GET, HTTP_HEAD, HTTP_OPTIONS, HTTP_TRACE, HTTP_DELETE, HTTP_PATCH, HTTP_POST or HTTP_PUT. Every function returns the raw data of the answer, its status and its headers.
- **HTTP_CONNECTION**: a struct with the server, port, base endpoint, basic authentication, HTTP proxy, headers, timeout and SSL settings, also for self-signed certificates.
- **Requests on the client**: the game of the player who runs the program sends the request, not the server: the player who pressed the button or flipped the lever, otherwise the owner of the trigger block. So programs reach what that player's computer reaches, like a home automation.
- **Waiting**: the CALL line waits for the answer while the server and other programs go on. Large answers are split for the network, up to 1 MiB by default.
- **Errors**: HTTP_STATUS (1000, with the answer still delivered), CLIENT_UNAVAILABLE (1001), REQUESTS_DISABLED (1002), REQUEST_FAILED (1003), REQUEST_TIMEOUT (1004) and RESPONSE_TOO_LARGE (1005).
- **Settings**: `config/c0de_net.properties` on the server (largest answer, requests per player) and `config/c0de_net-client.properties` for every player (`allowRequests`).
- **Handbook**: with Patchouli on Minecraft 1.21.1, a green book crafted from an INCLUDE block surrounded by eight strings.
