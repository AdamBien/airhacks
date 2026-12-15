/// Rewrites a text file in the voice of Yoda.
///
/// The agent loop is hosted by the native Copilot runtime, which the Copilot SDK
/// loads into this JVM. The file tools run in this JVM as well.
/// Nothing is persistent: model, system prompt and tools are passed with every
/// new session, and the session is closed after the transformation.
package airhacks.yoda.transformation;
