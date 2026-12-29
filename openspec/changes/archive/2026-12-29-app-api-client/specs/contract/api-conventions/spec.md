# Spec Delta

## MODIFIED Requirements

### Requirement: Creates are not resent automatically
The app SHALL NOT resend a create request on its own, including after a timeout or a lost response. It SHALL report the failure to the user, who decides what to do after reloading. This applies to every layer of the app, including the HTTP engine's own connection retries and any retry plugin, and equally to sign-in and token refresh requests. The HTTP engines' own retries SHALL be off or SHALL never resend these requests.

#### Scenario: Lost response
- **WHEN** the app sends a create request and gets no response
- **THEN** the app shows an error and does not send the request again on its own

#### Scenario: Server error on create
- **WHEN** the app sends a create request and gets a 5xx response
- **THEN** the app shows an error and does not send the request again on its own

#### Scenario: Connection drops after sending
- **WHEN** the connection drops after the app has sent a create or sign-in request and before any response arrives
- **THEN** the server receives the request exactly once
