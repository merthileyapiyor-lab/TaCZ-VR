"""Forge source -> this Fabric port: the part of the port that is only imports. Run on files copied over from the Forge
version (src/main/java), the hand made changes are listed in PORTING.md.

    python tools/port-imports.py src/main/java/com/taczvr/...
"""
import pathlib
import re
import sys

# these come from other mods or Fabric itself, the rest of net.minecraftforge is our own com.taczvr.forge
SPECIAL = [
    ('net.minecraftforge.common.ForgeConfigSpec', None),  # Forge Config API Port keeps the name
    ('net.minecraftforge.fml.config.ModConfig', None),
    ('net.minecraftforge.api.distmarker.Dist', 'net.fabricmc.api.EnvType'),
    ('net.minecraftforge.fml.LogicalSide', 'cn.sh1rocu.tacz.api.LogicalSide'),
    ('net.minecraftforge.client.event.InputEvent', 'cn.sh1rocu.tacz.api.event.InputEvent'),
    ('net.minecraftforge.client.event.RenderPlayerEvent', 'cn.sh1rocu.tacz.api.event.RenderPlayerEvent'),
    ('net.minecraftforge.event.entity.EntityJoinLevelEvent', 'cn.sh1rocu.tacz.api.event.EntityJoinLevelEvent'),
    ('net.minecraftforge.event.entity.player.PlayerEvent', 'cn.sh1rocu.tacz.api.event.PlayerEvent'),
    ('net.minecraftforge.client.event.ViewportEvent', 'cn.sh1rocu.simplebedrockmodel.api.event.ViewportEvent'),
    ('net.minecraftforge.common.util.FakePlayer', 'net.fabricmc.fabric.api.entity.FakePlayer'),
]


def port(text):
    text = re.sub(r'import net\.minecraftforge\.common\.util\.FakePlayerFactory;\n', '', text)
    text = text.replace('FakePlayerFactory.get(', 'FakePlayer.get(')
    for i, (old, new) in enumerate(SPECIAL):
        text = re.sub(re.escape(old) + r'\b', new or f'@@{i}@@', text)
    text = text.replace('net.minecraftforge.', 'com.taczvr.forge.')
    for i, (old, new) in enumerate(SPECIAL):
        if new is None:
            text = text.replace(f'@@{i}@@', old)
    # TaCZ's Fabric port names it after Iris, the methods are the same
    text = text.replace('com.tacz.guns.compat.oculus.OculusCompat', 'com.tacz.guns.compat.iris.IrisCompat').replace('OculusCompat.', 'IrisCompat.')
    text = text.replace('Dist.CLIENT', 'EnvType.CLIENT')
    text = text.replace('.getCapability(ForgeCapabilities.ITEM_HANDLER, null)', '.tacz$getItemHandler(null)')
    text = text.replace('import com.taczvr.forge.common.capabilities.ForgeCapabilities;\n', '')
    return text


for name in sys.argv[1:]:
    root = pathlib.Path(name)
    for path in root.rglob('*.java') if root.is_dir() else [root]:
        if 'com/taczvr/forge/' in path.as_posix() or 'com/taczvr/mixin/fabric/' in path.as_posix():
            continue
        old = path.read_text(encoding='utf-8')
        new = port(old)
        if new != old:
            path.write_text(new, encoding='utf-8', newline='\n')
            print(path)
