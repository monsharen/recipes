package se.lionsinvests.recipes.files;

import java.io.File;

import java.io.IOException;

public interface FileManager {

    void writeToFile(String targetFileName, String html);

    void writeRecipeToFile(String targetFileName, String html);

    void exportResource(String resourceName) throws Exception;
    void exportResource(String resourceName, File outputFile) throws Exception;

    /** Copies every file in a folder (recursively) into a folder of the same kind in the output. */
    void copyFolder(File sourceFolder, String targetFolderName) throws IOException;
}
