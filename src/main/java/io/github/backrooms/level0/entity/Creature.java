package io.github.backrooms.level0.entity;

/** Anything that is drawn by the mod's own creature renderer. */
public interface Creature {
    /** Which of its textures it uses. Zero is the usual look. */
    int variant();
}
