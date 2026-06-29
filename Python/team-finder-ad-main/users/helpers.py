import io
import random
import re

from django.contrib.auth import get_user_model
from django.core.files.base import ContentFile
from PIL import Image, ImageDraw, ImageFont

from users.constants import (
    AVATAR_BACKGROUND_COLORS,
    AVATAR_FONT_MAX_RATIO,
    AVATAR_SIZE,
    AVATAR_TEXT_COLOR,
    AVATAR_TEXT_Y_OFFSET_RATIO,
    FONT_PATHS,
    PHONE_DIGITS_COUNT,
)

_PHONE_RE = re.compile(rf"^(?:8|\+7)(\d{{{PHONE_DIGITS_COUNT}}})$")


def fix_phone(raw):
    match = _PHONE_RE.match(raw.strip())
    if not match:
        return None
    return "+7" + match.group(1)


def _load_font(size):
    for path in FONT_PATHS:
        try:
            return ImageFont.truetype(path, size)
        except OSError:
            continue
    return ImageFont.load_default()


def _fit_font(draw, character, side):
    font_size = int(side * AVATAR_FONT_MAX_RATIO)
    while font_size >= 12:
        font = _load_font(font_size)
        box = draw.textbbox((0, 0), character, font=font)
        width = box[2] - box[0]
        height = box[3] - box[1]
        if width <= side * AVATAR_FONT_MAX_RATIO and height <= side * AVATAR_FONT_MAX_RATIO:
            return font, width, height
        font_size -= 2
    font = _load_font(12)
    box = draw.textbbox((0, 0), character, font=font)
    return font, box[2] - box[0], box[3] - box[1]


def make_default_avatar(first_name):
    character = first_name[0].upper() if first_name else "?"
    background = random.choice(AVATAR_BACKGROUND_COLORS)
    image = Image.new("RGB", (AVATAR_SIZE, AVATAR_SIZE), background)
    draw = ImageDraw.Draw(image)
    font, text_width, text_height = _fit_font(draw, character, AVATAR_SIZE)
    y_offset = int(AVATAR_SIZE * AVATAR_TEXT_Y_OFFSET_RATIO)
    draw.text(
        (
            (AVATAR_SIZE - text_width) / 2,
            (AVATAR_SIZE - text_height) / 2 - y_offset,
        ),
        character,
        fill=AVATAR_TEXT_COLOR,
        font=font,
    )
    buffer = io.BytesIO()
    image.save(buffer, format="PNG")
    return ContentFile(buffer.getvalue(), name=f"av_{character.lower()}.png")


def random_phone():
    user_model = get_user_model()
    while True:
        number = "+7" + "".join(str(random.randint(0, 9)) for _ in range(PHONE_DIGITS_COUNT))
        if not user_model.objects.filter(phone=number).exists():
            return number
