#!/usr/bin/env python3
"""Draws the machine faces on Mekanism's own casing, so that they match the sides and the machines next to them.

Casings, ports and factory plates come from Mekanism's MIT-licensed sprites, read from the jar in the Gradle
cache. The mechanisms are drawn here. Like Mekanism's, they are plain grey when idle and coloured when running.
"""
import io
import json
import random
import zipfile
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/mekexothermic/textures/block/machine"
JAR = zipfile.ZipFile(next((Path.home() / ".gradle/caches/modules-2").rglob("Mekanism-1.21.1-10.7.20.86.jar")))

GREYS = {"#": 23, "=": 40, "%": 51, "-": 62, "+": 80, "o": 106, "O": 127, "*": 112}
# Idle and running.
COLOURS = {
    "w": ((45, 52, 56), (34, 100, 120)), "W": ((63, 71, 75), (96, 180, 196)),
    "f": ((46, 41, 39), (188, 80, 34)), "F": ((64, 57, 53), (246, 146, 60)),
    "h": ((60, 54, 44), (168, 106, 36)), "H": ((82, 73, 58), (228, 170, 72)),
    "p": ((50, 44, 54), (106, 58, 128)), "P": ((68, 60, 73), (188, 122, 208)),
    "g": ((47, 54, 44), (62, 110, 52)), "G": ((65, 74, 60), (132, 180, 84)),
    "e": ((47, 54, 50), (38, 146, 94)), "E": ((66, 75, 70), (92, 236, 158)),
    "s": ((37, 40, 39), (58, 132, 100)), "S": ((50, 54, 52), (150, 214, 180)),
    "c": ((74, 66, 60), (142, 94, 64)), "l": ((58, 58, 58), (84, 228, 140)),
}

# 12 x 12 pixels in the middle of a front. '.' is casing. A second drawing is for the running machine.
FRONTS = {
    "aquatic_entangler": ["""
%%%%%%%%%%%%
%w+ww+ww+ww%
%+o++o++o++%
%w+wW+ww+Ww%
%w+ww+Ww+ww%
%+o++o++o++%
%W+ww+ww+ww%
%w+Ww+wW+ww%
%+o++o++o++%
%w+ww+ww+wW%
%%%%%%%%%%%%
............"""],
    "aqueous_accumulator": ["""
%%%%%%%%%%%%
%####ww####%
%####wW####%
%###wwWw##*%
%###wWWw#*#%
%##wwWwww##%
%*#wWwwww##%
%##wWwwww##%
%##wwwwww##%
%###wwww###%
%%%%%%%%%%%%
............"""],
    "arcane_ensorcellator": ["""
%%%%%%%%%%%%
%##P####p##%
%####pP####%
%#p##Pp##P#%
%##########%
%#+oo##oo+#%
%#+oOooOo+#%
%#+oOooOo+#%
%#+oOooOo+#%
%#-++--++-#%
%%%%%%%%%%%%
............"""],
    "autonomous_activator": ["""
%%%%%%%%%%%%
%###+oo+###%
%###+oo+###%
%####OO####%
%#+++oo+++#%
%#o######o#%
%#o######o#%
%#Oo####oO#%
%##########%
%%%%%%%%%%%%
............
....%ll%....""", """
%%%%%%%%%%%%
%###+oo+###%
%###+oo+###%
%####oo####%
%####OO####%
%#+++oo+++#%
%##o####o##%
%##o####o##%
%##Oo##oO##%
%%%%%%%%%%%%
............
....%ll%...."""],
    "brine_crystallizer": ["""
%%%%%%%%%%%%
%#wwwwwwww#%
%#*wWwwWw*#%
%##*wWWw*##%
%###*ww*###%
%####WW####%
%##########%
%####WW####%
%#W#wWWw#W#%
%wWwWWwWwWw%
%%%%%%%%%%%%
............"""],
    "centrifuge": ["""
%%%%%%%%%%%%
%*########*%
%#+o####o+#%
%#oOo##oOo#%
%##oo++oo##%
%###+OO+###%
%###+OO+###%
%##oo++oo##%
%#oOo##oOo#%
%#+o####o+#%
%*########*%
%%%%ll%%%%%%"""],
    "charge_bench": ["""
%%%%%%%%%%%%
%#####eE###%
%####eE####%
%###eE#####%
%##eEEEEe##%
%####eEe###%
%####Ee####%
%###Ee#####%
%###e######%
%%%%%%%%%%%%
............
..%cc%%cc%.."""],
    "creature_encapsulator": ["""
%%%%%%%%%%%%
%##+oooo+##%
%#+*ssss++#%
%#*sSsssso#%
%#osSsssso#%
%#++%oo%++#%
%#++%oo%++#%
%#osssssso#%
%#+ssssss+#%
%##+oooo+##%
%%%%%%%%%%%%
............"""],
    "decoctive_diffuser": ["""
%%%%%%%%%%%%
%#p##P##p#P%
%P##p##P##p%
%##P##p##P#%
%#p##P##p##%
%###+oo+###%
%##+oooo+##%
%%%%%%%%%%%%
............
.%%%%%%%%%%.
.%pPppPPpp%.
.%%%%%%%%%%."""],
    "energy_limiter": ["""
%%%%%%%%%%%%
%##########%
%##o#++#o##%
%#+######+#%
%#o##e###o#%
%#####e####%
%#+####e#+#%
%#####+o###%
%##########%
%%%%%%%%%%%%
............
...%l%%l%..."""],
    "fluid_fabricator": ["""
%%%%%%%%.%%%
%#+##+#%.%w%
%#o##o#%.%W%
%######%.%w%
%wWwwWw%.%w%
%wwWwww%.%W%
%WwwwWw%.%w%
%%%%%%%%.%%%
............
.%%%%%%%%%%.
.%########%.
.%%%%%%%%%%."""],
    "fluid_transposer": ["""
..%%%%%%%%..
.%########%.
%##+oooo+##%
%#+wwwwww+#%
%#owWWwwwo#%
%#owWwwwwo#%
%#owwwwwwo#%
%#owwwwWwo#%
%#+wwwwww+#%
%##+oooo+##%
.%########%.
..%%%%%%%%.."""],
    "fluid_valve": ["""
..%%%%%%%%..
.%##+oo+##%.
%##o####o##%
%#o#+oo+#o#%
%+##o##o##+%
%o#o#WW#o#o%
%o#o#WW#o#o%
%+##o##o##+%
%#o#+oo+#o#%
%##o####o##%
.%##+oo+##%.
..%%%%%%%%.."""],
    "hive_hopper": ["""
%%%%%%%%%%%%
%#HH##HH##H%
%HhhHHhhHHh%
%HhhHHhhHHh%
%#HH##HH##H%
%H##HH##HH#%
%hHHhhHHhhH%
%hHHhhHHhhH%
%H##HH##HH#%
%%%%%%%%%%%%
............
...%%hh%%..."""],
    "igneous_extruder": ["""
%%%%%%%%%%%%
%wW######Ff%
%wW######Ff%
%wWw####fFf%
%#wWw##fFf#%
%##wW##Ff##%
%##########%
%##+oOOo+##%
%##oo+ooo##%
%##o+oo+o##%
%%%%%%%%%%%%
............"""],
    "induction_reclaimer": ["""
%%%%%%%.%%%%
%SSssss%.%#%
%Ssssss%.%#%
%%%%%%%%.%%%
............
%%%%%%%%%%%%
%##########%
%##f####f##%
%#fFf##fFf#%
%fFFFffFFFf%
%%%%%%%%%%%%
............"""],
    "mechanical_press": ["""
%%%%%%%%%%%%
%##+oooo+##%
%##+oooo+##%
%##OOOOOO##%
%##########%
%##########%
%##########%
%##ffffff##%
%+oooooooo+%
%%%%%%%%%%%%
............
..%%.%%.%%..""", """
%%%%%%%%%%%%
%##+oooo+##%
%##+oooo+##%
%##+oooo+##%
%##+oooo+##%
%##OOOOOO##%
%##FFFFFF##%
%##ffffff##%
%+oooooooo+%
%%%%%%%%%%%%
............
..%%.%%.%%.."""],
    "nullifier": ["""
%%%%%%%%%%%%
%##########%
%+o+o++o+o+%
%##########%
%##########%
%+o+o++o+o+%
%##########%
%#f##ff##f#%
%fFffFFffFf%
%%%%%%%%%%%%
............
..%%%%%%%%.."""],
    "organic_infuser": ["""
%%%%%%%%%%%%
%#*###GG##*%
%*##GgG##*#%
%###gGGG*##%
%##GGgG*###%
%###Ggg#GG#%
%#*GGgGGg##%
%*###gg####%
%##g#gg#g##%
%cccccccccc%
%%%%%%%%%%%%
............"""],
    "potion_brewer": ["""
%%%%%%%%%%%%
%####+o####%
%####*+####%
%####*+####%
%###*##+###%
%##*####+##%
%##*pPpp+##%
%#*ppPPpp+#%
%#*pPpppp+#%
%##+++o++##%
%%%%%%%%%%%%
............"""],
    "pulverizer": ["""
%%%%%%%%%%%%
%##########%
%oOoOoOoOoO%
%-+-+-+-+-+%
%##########%
%OoOoOoOoOo%
%+-+-+-+-+-%
%##########%
%%%%%%%%%%%%
............
..%######%..
..%ffffff%..""", """
%%%%%%%%%%%%
%##########%
%-+-+-+-+-+%
%oOoOoOoOoO%
%##f##f#f##%
%+-+-+-+-+-%
%OoOoOoOoOo%
%##########%
%%%%%%%%%%%%
............
..%fFffFf%..
..%FFfFFF%.."""],
    "rock_melter": ["""
%%%%%%%%%%%%
%#o######o#%
%#o######o#%
%#oFffFffo#%
%#offFffFo#%
%#oFffFffo#%
%#+ofFFfo+#%
%##+oooo+##%
%##########%
%#f#ff#ff#f%
%%%%%%%%%%%%
............"""],
    "terrain_breaker": ["""
%%%%%%%%%%%%
%#+o#++#o+#%
%+oO+oo+Oo+%
%oO+oooo+Oo%
%#+oo++oo+#%
%+oo+==+oo+%
%+oo+==+oo+%
%#+oo++oo+#%
%oO+oooo+Oo%
%+oO+oo+Oo+%
%#+o#++#o+#%
%%%%ll%%%%%%"""],
    "tinker_bench": ["""
%%%%%%%%%%%%
%#o#o##ooo#%
%#o+o##oOo#%
%#+o+###+##%
%##o####+##%
%##o####+##%
%##+####-##%
%%%%%%%%%%%%
............
%%%%%..%%%%%
%#ll%..%oo#%
%%%%%..%%%%%"""],
    "vacuumulator": ["""
..%%%%%%%%..
.%##+##oo#%.
%#+o+#oo+##%
%#ooo#o+#+#%
%##oo++#oo#%
%###+OO+oo+%
%+oo+OO+###%
%#oo#++oo##%
%#+#+o#ooo#%
%##+oo#+o+#%
.%#oo##+##%.
..%%%ll%%%.."""],
}
CENTRIFUGE_TURNED = """
%%%%%%%%%%%%
%*###++###*%
%####oo####%
%####Oo####%
%####oo####%
%+oOo+O+oo+%
%+oo+O+oOo+%
%####oo####%
%####oO####%
%####oo####%
%*###++###*%
%%%%ll%%%%%%"""

# Tops, over the whole plate.
TOPS = {
    "charge_surface": """
%%%%%%%%%%%%
%++++++++++%
%+%%%%%%%%+%
%+%##ee##%+%
%+%#eEEe#%+%
%+%eEEEEe%+%
%+%eEEEEe%+%
%+%#eEEe#%+%
%+%##ee##%+%
%+%%%%%%%%+%
%++++++++++%
%%%%%%%%%%%%""",
    "vise_surface": """
............
..%%%%%%%%..
..%oOOOOo%..
..%%%oo%%%..
.%%##oo##%%.
.%o##++##o%.
.%o##++##o%.
.%%##oo##%%.
..%%%oo%%%..
..%oOOOOo%..
..%%%%%%%%..
............""",
    "grow_cover": """
%%%%%%%%%%%%
%*###GG###*%
%##GgGGg##*%
%#GGgg#GGg#%
%##gG*#gGG#%
%GGg*##*gG#%
%gGG###GGgG%
%#gG*#gGg##%
%##GGgGG*#G%
%*#gGG##gGg%
%**##gG##*#%
%%%%%%%%%%%%""",
}

# 8 x 5 pixels behind the window of a factory.
FACTORIES = {
    "brewing": "###oo### ###*+### ##*pp+## #*pPPp+# #+pppp+#",
    "centrifuging": "oO####Oo #oo##oo# ##+OO+## #oo##oo# oO####Oo",
    "crystallizing": "wWwwwWww #*wWWw*# ###ww### #W#WW#W# wWwWWwWw",
    "fluid_transposing": "##+oo+## #+wWww+# #owWwwo# #+wwww+# ##+oo+##",
    "metal_reclaiming": "######## #f####f# fFf##fFf fFFffFFf FFFFFFFF",
    "organic_infusing": "*##GG##* ##GgGG*# #GGgG#G# ##ggGGg# cccccccc",
    "pressing": "##oooo## ##OOOO## ######## ##ffff## +oooooo+",
    "pulverizing": "oOoOoOoO -+-+-+-+ ######## OoOoOoOo +-+-+-+-",
    "rock_melting": "#o####o# #oFffFo# #offFfo# #+oFfo+# ##+oo+##",
}
FACTORIES_RUNNING = {
    "centrifuging": "###oo### ###Oo### oOo+Ooo# ###oO### ###oo###",
    "pressing": "##oooo## ##oooo## ##OOOO## ##FFFF## +oooooo+",
    "pulverizing": "-+-+-+-+ oOoOoOoO #f#fFf## +-+-+-+- OoOoOoOo",
}


def mekanism(name):
    return Image.open(io.BytesIO(JAR.read(f"assets/mekanism/textures/block/{name}.png"))).convert("RGBA")


def draw(base, rows, at, running, seed):
    image = base.copy()
    noise = random.Random(seed)
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            grain = noise.randint(-3, 3)
            if key == ".":
                continue
            colour = (GREYS[key],) * 3 if key in GREYS else COLOURS[key][running]
            image.putpixel((x + at[0], y + at[1]), tuple(max(0, c + grain) for c in colour) + (255,))
    return image


def save(image, name):
    path = OUT / f"{name}.png"
    path.parent.mkdir(exist_ok=True)
    image.save(path, optimize=True)


def animate(frames, name, ticks):
    strip = Image.new("RGBA", (16, 16 * len(frames)))
    for i, frame in enumerate(frames):
        strip.paste(frame, (0, 16 * i))
    save(strip, name)
    (OUT / f"{name}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": ticks}}, indent=2) + "\n")


def with_port(plate, led):
    """Mekanism's square socket in the middle of a plate, with the coloured ring of one of its port types."""
    image = plate.copy()
    image.alpha_composite(mekanism("models/ports").crop((0, 8, 8, 16)), (4, 4))
    image.alpha_composite(mekanism("models/ports_led").crop(led), (4, 4))
    return image


def main():
    casing = mekanism("enrichment_chamber/back")
    for name, drawings in FRONTS.items():
        idle, running = (drawings[0].split(), drawings[-1].split())
        save(draw(casing, idle, (2, 2), False, name), name)
        if name in ("energy_limiter", "fluid_valve"):
            save(draw(casing, idle, (2, 2), True, name), name)
        elif name == "centrifuge":
            animate([draw(casing, rows, (2, 2), True, name) for rows in (idle, CENTRIFUGE_TURNED.split())], "centrifuge_active", 3)
        elif name == "mechanical_press":
            animate([draw(casing, rows, (2, 2), True, name) for rows in (idle, running)], "mechanical_press_active", 8)
        else:
            save(draw(casing, running, (2, 2), True, name), f"{name}_active")

    top = mekanism("crusher/top")
    plate = mekanism("enrichment_chamber/top").crop((2, 1, 14, 9))
    top.paste(plate, (2, 2))
    top.paste(plate.crop((0, 2, 12, 6)), (2, 10))
    for name, rows in TOPS.items():
        save(draw(top, rows.split(), (2, 2), False, name), name)
        if name != "vise_surface":
            save(draw(top, rows.split(), (2, 2), True, name), f"{name}_active")

    save(with_port(mekanism("enrichment_chamber/back"), (0, 8, 8, 16)), "fluid_side")
    plain = mekanism("factory/factory_front_back")
    save(with_port(plain, (0, 8, 8, 16)), "factory_back")
    save(draw(plain, "%%%%%%%%%% %========% %%%%%%%%%% %========% %%%%%%%%%% %========% %%%%%%%%%%".split(), (3, 2), False, "side"), "factory_side")
    front = mekanism("factory/enriching/enriching_factory_front")
    front.paste(plain.crop((2, 2, 14, 10)), (2, 2))
    for name, idle in FACTORIES.items():
        for running, rows in ((False, idle), (True, FACTORIES_RUNNING.get(name, idle))):
            window = ["%" * 10] + [f"%{row}%" for row in rows.split()] + ["-" * 10]
            save(draw(front, window, (3, 3), running, name), f"factory/{name}" + "_active" * running)


if __name__ == "__main__":
    main()
