/// Access to the text files of the working directory, exposed to the agent as tools.
///
/// The paths are chosen by the model. Everything resolving outside of the
/// working directory is rejected, so a misguided tool call cannot reach other files.
package airhacks.yoda.files;
