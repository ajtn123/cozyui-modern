#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Subset the pinned Tabler Icons Webfont TTF (requires fonttools==4.63.0)."""

import argparse
import hashlib
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont


SOURCE_SHA256 = 'a9e331c852e59df002de9274d0931772dae78065d7382de0a844b4cd8b4cf81e'
# alert-triangle, arrow-down, arrow-right, box, check, chevron-left, chevron-right, info-circle, message-circle, minus, plus, search, x, flame, hand-stop, question-mark, message-circle-off, pyramid, trash-x, hammer
GLYPHS = {0xEA06, 0xEA16, 0xEA1F, 0xEA45, 0xEA5E, 0xEA60, 0xEA61, 0xEAC5, 0xEAED, 0xEAF2, 0xEB0B, 0xEB1C, 0xEB55, 0xEC2C, 0xEC2E, 0xEC9D, 0xED40, 0xEEC5, 0xEF88, 0xEF91}
# Cartography lock and enchantment tiers.
GLYPHS |= {0xEAE2, 0xEDF1, 0xEDF2, 0xEDF3}
# Shared icons: alert-circle, external-link, mail, music, news, world, language, device-tv-old, mail-down.
GLYPHS |= {0xEA05, 0xEA99, 0xEAE5, 0xEAFC, 0xEAFD, 0xEB54, 0xEBBE, 0xF1D3, 0xF93D}
# Realms player role indicator.
GLYPHS.add(0xED12)
# Spectator menu: ban, user, and users.
GLYPHS |= {0xEA2E, 0xEB4D, 0xEBF2}
# Tutorial book/tree and system toast exclamation mark.
GLYPHS |= {0xEA39, 0xEF01, 0xEFB4}
# Shared widget icons: open lock and book-page arrows.
GLYPHS |= {0xEAE1, 0xEB77, 0xEB78}
# Statistics item categories and their sort chevrons.
GLYPHS |= {0xEA5F, 0xEA62, 0xEF4F, 0xF13C, 0xFAFC, 0xFD87, 0xFD8D}
# Xaero’s Minimap death waypoint.
GLYPHS.add(0xF292)
OUTPUT = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/cozyui_modern/font/tabler-icons.ttf'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('font', type=Path, help='dist/fonts/tabler-icons.ttf from @tabler/icons-webfont 3.33.0')
    source = parser.parse_args().font
    if hashlib.sha256(source.read_bytes()).hexdigest() != SOURCE_SHA256:
        parser.error('font does not match the pinned Tabler Icons Webfont 3.33.0 file')

    options = subset.Options()
    # Retain attribution and other metadata from the original font.
    options.name_IDs = ['*']
    options.name_languages = ['*']
    options.name_legacy = True
    with TTFont(source, recalcTimestamp=False) as font:
        sub = subset.Subsetter(options=options)
        sub.populate(unicodes=GLYPHS)
        sub.subset(font)
        if set(font.getBestCmap()) != GLYPHS:
            raise RuntimeError('unexpected character map after subsetting')
        OUTPUT.parent.mkdir(parents=True, exist_ok=True)
        font.save(OUTPUT)


if __name__ == '__main__':
    main()
