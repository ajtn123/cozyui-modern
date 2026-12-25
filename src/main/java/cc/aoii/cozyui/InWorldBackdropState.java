// SPDX-License-Identifier: GPL-3.0-only
package cc.aoii.cozyui;

/** Marks a shared backdrop only for this frame's GUI extraction. */
public interface InWorldBackdropState {
    void cozyui$markSharedBackdrop(int x, int y, int width, int height);
    boolean cozyui$containsSharedBackdrop(int x, int y, int width, int height);
}
