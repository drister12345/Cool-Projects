package org.timeloop.engine;

import org.lwjgl.system.MemoryStack;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.stb.STBImage.*;

public class TextureLoader {

    public static int loadTexture(String filePath) {
        int width;
        int height;
        ByteBuffer data;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);

            // Set flip vertically on load
            stbi_set_flip_vertically_on_load(true);

            data = stbi_load(filePath, w, h, channels, 0);
            if (data == null) {
                throw new RuntimeException("Failed to load texture file [" + filePath + "] due to: " + stbi_failure_reason());
            }

            width = w.get();
            height = h.get();
            int channelCount = channels.get();

            int textureId = glGenTextures();
            glBindTexture(GL_TEXTURE_2D, textureId);

            // GL_NEAREST for crisp pixel art
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

            int format = GL_RGB;
            if (channelCount == 4) {
                format = GL_RGBA;
            } else if (channelCount == 1) {
                format = GL_RED;
            }

            glTexImage2D(GL_TEXTURE_2D, 0, format, width, height, 0, format, GL_UNSIGNED_BYTE, data);
            
            stbi_image_free(data);
            
            glBindTexture(GL_TEXTURE_2D, 0);
            return textureId;
        }
    }
}
