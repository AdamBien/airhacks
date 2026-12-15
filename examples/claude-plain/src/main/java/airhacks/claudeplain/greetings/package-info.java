/// Sends a greeting to Claude and shows the answer in the terminal.
///
/// - Talks to the official Messages API (`POST /v1/messages`) over `java.net.http` — no SDK, the project stays dependency-free; JSON is handled by the vendored `org.json` sources.
/// - The API key comes from `ANTHROPIC_API_KEY`; `ANTHROPIC_BASE_URL` redirects the call, which is also how the tests run against a local stub.
/// - Server-side refusal fallbacks are enabled, so a declined request is retried by the API on a fallback model; the reply names the model that answered.
/// - Prompt, answer and token usage each get their own colour; failures go to stderr with exit code 1.
package airhacks.claudeplain.greetings;
