import { Injectable } from '@angular/core';
import confetti from 'canvas-confetti';

/** Brand colours used across confetti bursts */
const BRAND_COLORS   = ['#7c3aed', '#10b981', '#f59e0b', '#0ea5e9', '#ec4899'];
const SPARKLE_COLORS = ['#ffffff', '#fef3c7', '#ede9fe', '#d1fae5'];

@Injectable({ providedIn: 'root' })
export class CelebrationService {

  /**
   * Fire a small confetti burst centred on `element`.
   * If no element is given, the burst originates from the top-centre of the viewport.
   */
  celebrate(element?: HTMLElement | null): void {
    const origin = this.getOrigin(element);

    // ── Burst 1: main colourful burst ─────────────────────────────────────
    confetti({
      particleCount: 70,
      spread       : 60,
      origin,
      colors       : BRAND_COLORS,
      startVelocity: 30,
      gravity      : 1.1,
      scalar       : 0.85,
      ticks        : 130,
      disableForReducedMotion: true,
    });

    // ── Burst 2: soft sparkle halo (delayed 140 ms) ───────────────────────
    setTimeout(() => {
      confetti({
        particleCount: 28,
        spread       : 90,
        origin,
        colors       : SPARKLE_COLORS,
        startVelocity: 18,
        gravity      : 0.8,
        scalar       : 0.55,
        shapes       : ['circle'],
        ticks        : 110,
        disableForReducedMotion: true,
      });
    }, 140);

    // ── Burst 3: quick ribbon pop (delayed 260 ms) ────────────────────────
    setTimeout(() => {
      confetti({
        particleCount: 20,
        angle        : 90,
        spread       : 40,
        origin,
        colors       : BRAND_COLORS,
        startVelocity: 22,
        gravity      : 1.3,
        scalar       : 1.1,
        shapes       : ['square'],
        ticks        : 90,
        disableForReducedMotion: true,
      });
    }, 260);
  }

  // ── helpers ──────────────────────────────────────────────────────────────

  private getOrigin(element?: HTMLElement | null): { x: number; y: number } {
    if (!element) return { x: 0.5, y: 0.35 };

    const rect = element.getBoundingClientRect();
    return {
      x: Math.min(Math.max((rect.left + rect.width  / 2) / window.innerWidth,  0.05), 0.95),
      y: Math.min(Math.max((rect.top  + rect.height / 2) / window.innerHeight, 0.05), 0.95),
    };
  }
}

