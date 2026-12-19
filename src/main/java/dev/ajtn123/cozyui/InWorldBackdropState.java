// SPDX-License-Identifier: GPL-3.0-only
package dev.ajtn123.cozyui;

/** Marks a shared backdrop only for this frame's GUI extraction. */
public interface InWorldBackdropState {
    void cozyui$markSharedBackdrop();
    boolean cozyui$hasSharedBackdrop();
}
