package com.docguard.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "docguard",
        mixinStandardHelpOptions = true,
        version = "0.1.0",
        subcommands = {CheckCommand.class, SyncCommand.class},
        description = "Static documentation drift checker and sync utility for Spring REST APIs.")
public class DocGuardCli {
    public static void main(String[] args) {
        int exitCode = createCommandLine().execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static CommandLine createCommandLine() {
        return new CommandLine(new DocGuardCli()).setExecutionExceptionHandler((exception, commandLine, parseResult) -> {
            commandLine.getErr().println("Error: " + exception.getMessage());
            return commandLine.getCommandSpec().exitCodeOnExecutionException();
        });
    }
}
