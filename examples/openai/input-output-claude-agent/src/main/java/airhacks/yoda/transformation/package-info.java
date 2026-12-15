/// Rewrites a text file in the voice of Yoda.
///
/// The agent loop runs in this JVM on top of the OpenAI Responses API: a request is
/// repeated with the results of the requested tool calls until the model answers
/// without asking for a tool. The file tools run in this JVM as well.
/// Model, system prompt and tools are sent with every request, nothing has to be created in advance.
package airhacks.yoda.transformation;
