/// Rewrites a text file in the voice of Yoda.
///
/// The agent loop is hosted by Claude Managed Agents, the file tools run in this JVM.
/// Agent and environment are persistent on the server: they are created on the first
/// run and referenced by their stored ids afterwards. A changed agent definition
/// therefore needs a new agent, which a removed reference file triggers.
package airhacks.yoda.transformation;
