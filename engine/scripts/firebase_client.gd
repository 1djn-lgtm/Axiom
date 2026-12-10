extends Node
class_name AxiomCloud

signal session_changed(signed_in: bool, email: String)

const AUTH_BASE := "https://identitytoolkit.googleapis.com/v1"
const TOKEN_BASE := "https://securetoken.googleapis.com/v1"
const FIRESTORE_BASE := "https://firestore.googleapis.com/v1"

var api_key := ""
var project_id := ""
var id_token := ""
var refresh_token := ""
var user_id := ""
var user_email := ""
var email_verified := false
var token_expires_at := 0

func _ready() -> void:
    _load_configuration()

func _load_configuration() -> void:
    var config := ConfigFile.new()
    var error := config.load("res://firebase_config.cfg")
    if error != OK:
        error = config.load("user://axiom_firebase.cfg")
    if error == OK:
        api_key = str(config.get_value("firebase", "api_key", "")).strip_edges()
        project_id = str(config.get_value("firebase", "project_id", "")).strip_edges()

func is_configured() -> bool:
    return not api_key.is_empty() and not project_id.is_empty()

func is_authenticated() -> bool:
    return not id_token.is_empty() and not user_id.is_empty()

func has_email_account() -> bool:
    return is_authenticated() and not user_email.is_empty()

func _request(
    url: String,
    method: HTTPClient.Method,
    body: String = "",
    bearer_token: String = "",
    content_type: String = "application/json"
) -> Dictionary:
    var client := HTTPRequest.new()
    client.timeout = 25.0
    add_child(client)

    var headers := PackedStringArray([
        "Accept: application/json",
        "Content-Type: " + content_type
    ])
    if not bearer_token.is_empty():
        headers.append("Authorization: Bearer " + bearer_token)

    var start_error := client.request(url, headers, method, body)
    if start_error != OK:
        client.queue_free()
        return {
            "ok": false,
            "status": 0,
            "error": "Network request could not be started: " + error_string(start_error)
        }

    var completed: Array = await client.request_completed
    client.queue_free()

    var transport_result := int(completed[0])
    var status_code := int(completed[1])
    var response_body: PackedByteArray = completed[3]
    if transport_result != HTTPRequest.RESULT_SUCCESS:
        return {
            "ok": false,
            "status": status_code,
            "error": "Network connection failed. Check your internet connection."
        }

    var parsed: Variant = JSON.parse_string(response_body.get_string_from_utf8())
    var payload: Dictionary = parsed if parsed is Dictionary else {}
    var successful := status_code >= 200 and status_code < 300
    return {
        "ok": successful,
        "status": status_code,
        "data": payload,
        "error": _firebase_error(payload) if not successful else ""
    }

func _firebase_error(payload: Dictionary) -> String:
    var error_data: Dictionary = payload.get("error", {})
    var code := str(error_data.get("message", ""))
    match code:
        "EMAIL_EXISTS":
            return "This email already has an Axiom account. Sign in instead."
        "EMAIL_NOT_FOUND", "INVALID_PASSWORD", "INVALID_LOGIN_CREDENTIALS":
            return "The email or password is incorrect."
        "INVALID_EMAIL":
            return "Enter a valid email address."
        "WEAK_PASSWORD":
            return "Use a stronger password with at least 6 characters."
        "USER_DISABLED":
            return "This account has been disabled."
        "TOO_MANY_ATTEMPTS_TRY_LATER":
            return "Too many attempts. Please try again later."
        "INVALID_ID_TOKEN", "TOKEN_EXPIRED":
            return "Your session expired. Please sign in again."
        "OPERATION_NOT_ALLOWED":
            return "Email and password sign-in is not enabled in Firebase Authentication."
        "PROJECT_NOT_FOUND":
            return "The Firebase project configuration is incorrect."
        "QUOTA_EXCEEDED":
            return "The Firebase request quota has been reached."
        _:
            return code.replace("_", " ").capitalize() if not code.is_empty() else "Firebase request failed."

func _auth_post(endpoint: String, payload: Dictionary) -> Dictionary:
    if not is_configured():
        return {"ok": false, "error": "Cloud accounts are not configured. Add the Firebase web API key and project ID."}
    var url := AUTH_BASE + "/" + endpoint + "?key=" + api_key.uri_encode()
    return await _request(url, HTTPClient.METHOD_POST, JSON.stringify(payload))

func _accept_session(data: Dictionary) -> void:
    id_token = str(data.get("idToken", ""))
    refresh_token = str(data.get("refreshToken", ""))
    user_id = str(data.get("localId", ""))
    user_email = str(data.get("email", ""))
    email_verified = bool(data.get("emailVerified", false))
    token_expires_at = int(Time.get_unix_time_from_system()) + int(str(data.get("expiresIn", "3600")))
    session_changed.emit(has_email_account(), user_email)

func _clear_session() -> void:
    id_token = ""
    refresh_token = ""
    user_id = ""
    user_email = ""
    email_verified = false
    token_expires_at = 0
    session_changed.emit(false, "")

func sign_in_anonymously() -> Dictionary:
    var response := await _auth_post("accounts:signUp", {"returnSecureToken": true})
    if response.ok:
        _accept_session(response.data)
    return response

func sign_in(email: String, password: String) -> Dictionary:
    var safe_email := email.strip_edges().to_lower()
    if not safe_email.contains("@") or password.length() < 6:
        return {"ok": false, "error": "Enter a valid email and a password of at least 6 characters."}
    var response := await _auth_post("accounts:signInWithPassword", {
        "email": safe_email,
        "password": password,
        "returnSecureToken": true
    })
    if response.ok:
        _accept_session(response.data)
    return response

func reauthenticate(email: String, password: String) -> Dictionary:
    if not has_email_account():
        return {"ok": false, "error": "Sign in to the email account before confirming this action."}
    var expected_uid := user_id
    var response := await _auth_post("accounts:signInWithPassword", {
        "email": email.strip_edges().to_lower(),
        "password": password,
        "returnSecureToken": true
    })
    if not response.ok:
        return response
    if str(response.data.get("localId", "")) != expected_uid:
        return {"ok": false, "error": "The credentials do not match the currently signed-in account."}
    _accept_session(response.data)
    return {"ok": true}

func create_account(email: String, password: String) -> Dictionary:
    var safe_email := email.strip_edges().to_lower()
    if not safe_email.contains("@") or password.length() < 6:
        return {"ok": false, "error": "Enter a valid email and a password of at least 6 characters."}
    if not is_authenticated():
        var guest_result := await sign_in_anonymously()
        if not guest_result.ok:
            return guest_result
    var response := await _auth_post("accounts:update", {
        "idToken": id_token,
        "email": safe_email,
        "password": password,
        "returnSecureToken": true
    })
    if response.ok:
        _accept_session(response.data)
    return response

func send_password_reset(email: String) -> Dictionary:
    var safe_email := email.strip_edges().to_lower()
    if not safe_email.contains("@"):
        return {"ok": false, "error": "Enter the email address for your account first."}
    return await _auth_post("accounts:sendOobCode", {
        "requestType": "PASSWORD_RESET",
        "email": safe_email
    })

func send_verification_email() -> Dictionary:
    if not is_authenticated():
        return {"ok": false, "error": "Sign in before requesting email verification."}
    var fresh := await _ensure_fresh_token()
    if not fresh.ok:
        return fresh
    return await _auth_post("accounts:sendOobCode", {
        "requestType": "VERIFY_EMAIL",
        "idToken": id_token
    })

func sign_out() -> void:
    _clear_session()

func _ensure_fresh_token() -> Dictionary:
    if not is_authenticated():
        return {"ok": false, "error": "Sign in to your Axiom account first."}
    var now := int(Time.get_unix_time_from_system())
    if now < token_expires_at - 90:
        return {"ok": true}
    if refresh_token.is_empty():
        _clear_session()
        return {"ok": false, "error": "Your session expired. Please sign in again."}

    var url := TOKEN_BASE + "/token?key=" + api_key.uri_encode()
    var form_body := "grant_type=refresh_token&refresh_token=" + refresh_token.uri_encode()
    var response := await _request(
        url,
        HTTPClient.METHOD_POST,
        form_body,
        "",
        "application/x-www-form-urlencoded"
    )
    if not response.ok:
        _clear_session()
        return response

    var data: Dictionary = response.data
    id_token = str(data.get("id_token", ""))
    refresh_token = str(data.get("refresh_token", refresh_token))
    user_id = str(data.get("user_id", user_id))
    token_expires_at = now + int(str(data.get("expires_in", "3600")))
    return {"ok": not id_token.is_empty(), "error": "Could not refresh the Firebase session." if id_token.is_empty() else ""}

func _document_url() -> String:
    return FIRESTORE_BASE + "/projects/" + project_id.uri_encode() + "/databases/(default)/documents/users/" + user_id.uri_encode() + "?key=" + api_key.uri_encode()

func _field_integer(fields: Dictionary, name: String, fallback: int = 0) -> int:
    var field: Dictionary = fields.get(name, {})
    return int(str(field.get("integerValue", fallback)))

func _field_string(fields: Dictionary, name: String, fallback: String = "") -> String:
    var field: Dictionary = fields.get(name, {})
    return str(field.get("stringValue", fallback))

func load_profile() -> Dictionary:
    var fresh := await _ensure_fresh_token()
    if not fresh.ok:
        return fresh
    var response := await _request(_document_url(), HTTPClient.METHOD_GET, "", id_token)
    if int(response.status) == 404:
        return {
            "ok": true,
            "exists": false,
            "profile": {}
        }
    if not response.ok:
        return response
    var fields: Dictionary = response.data.get("fields", {})
    var profile := {
        "xp": _field_integer(fields, "xp"),
        "lessonsDone": _field_integer(fields, "lessonsDone"),
        "streak": _field_integer(fields, "streak"),
        "language": _field_string(fields, "language", "RU"),
        "displayName": _field_string(fields, "displayName"),
        "avatarId": _field_string(fields, "avatarId", "alex"),
        "educationCountry": _field_string(fields, "educationCountry", "RU"),
        "institutionType": _field_string(fields, "institutionType", "SCHOOL"),
        "institutionName": _field_string(fields, "institutionName"),
        "classLevel": _field_integer(fields, "classLevel", 1),
        "studyProgram": _field_string(fields, "studyProgram", "GENERAL"),
        "studyLanguage": _field_string(fields, "studyLanguage", "RU"),
        "examGoal": _field_string(fields, "examGoal", "NONE"),
        "desktopSkillState": _field_string(fields, "desktopSkillState")
    }
    return {"ok": true, "exists": true, "profile": profile}

func sync_profile(
    xp: int,
    lessons_done: int,
    streak: int,
    language: String,
    display_name: String,
    avatar_id: String,
    desktop_skill_state: String,
    education_profile: Dictionary = {}
) -> Dictionary:
    var fresh := await _ensure_fresh_token()
    if not fresh.ok:
        return fresh
    var current := await load_profile()
    if not current.ok:
        return current

    var existing: Dictionary = current.get("profile", {})
    var safe_language := language if language in ["RU", "EN", "ZH"] else "RU"
    var safe_avatar := avatar_id if avatar_id in ["alex", "rina"] else "alex"
    var safe_name := display_name.strip_edges().substr(0, 24)
    var fields := {
        "xp": {"integerValue": str(maxi(xp, int(existing.get("xp", 0))))},
        "lessonsDone": {"integerValue": str(maxi(lessons_done, int(existing.get("lessonsDone", 0))))},
        "streak": {"integerValue": str(maxi(streak, int(existing.get("streak", 0))))},
        "language": {"stringValue": safe_language},
        "skillState": {"stringValue": ""},
        "desktopSkillState": {"stringValue": desktop_skill_state.substr(0, 200000)},
        "displayName": {"stringValue": safe_name},
        "avatarId": {"stringValue": safe_avatar},
        "educationCountry": {"stringValue": str(education_profile.get("educationCountry", "RU"))},
        "institutionType": {"stringValue": str(education_profile.get("institutionType", "SCHOOL"))},
        "institutionName": {"stringValue": str(education_profile.get("institutionName", "")).substr(0, 100)},
        "classLevel": {"integerValue": str(clampi(int(education_profile.get("classLevel", 1)), 0, 12))},
        "studyProgram": {"stringValue": str(education_profile.get("studyProgram", "GENERAL"))},
        "studyLanguage": {"stringValue": str(education_profile.get("studyLanguage", "RU"))},
        "examGoal": {"stringValue": str(education_profile.get("examGoal", "NONE"))},
        "updatedAt": {"timestampValue": Time.get_datetime_string_from_system(true)}
    }

    var url := _document_url()
    var method := HTTPClient.METHOD_PATCH
    if not bool(current.get("exists", false)):
        method = HTTPClient.METHOD_POST
        url = FIRESTORE_BASE + "/projects/" + project_id.uri_encode() + "/databases/(default)/documents/users?documentId=" + user_id.uri_encode() + "&key=" + api_key.uri_encode()
    else:
        var mask := PackedStringArray()
        for field_name in ["xp", "lessonsDone", "streak", "language", "desktopSkillState", "displayName", "avatarId", "educationCountry", "institutionType", "institutionName", "classLevel", "studyProgram", "studyLanguage", "examGoal", "updatedAt"]:
            mask.append("updateMask.fieldPaths=" + field_name.uri_encode())
        url = url.replace("?key=" + api_key.uri_encode(), "?" + "&".join(mask) + "&key=" + api_key.uri_encode())

    var body := JSON.stringify({"fields": fields})
    var response := await _request(url, method, body, id_token)
    return response

func delete_account() -> Dictionary:
    var fresh := await _ensure_fresh_token()
    if not fresh.ok:
        return fresh
    var delete_document := await _request(_document_url(), HTTPClient.METHOD_DELETE, "", id_token)
    if not delete_document.ok and int(delete_document.status) != 404:
        return delete_document
    var response := await _auth_post("accounts:delete", {"idToken": id_token})
    if response.ok:
        _clear_session()
    return response
