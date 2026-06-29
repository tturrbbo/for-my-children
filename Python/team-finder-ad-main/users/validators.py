from urllib.parse import urlparse

from django.core.exceptions import ValidationError


def check_github(value):
    if not value:
        return
    u = urlparse(value)
    if u.scheme not in ("http", "https"):
        raise ValidationError("Ссылка на GitHub должна быть валидной ссылкой.")
    host = u.netloc.lower().replace("www.", "")
    if host != "github.com":
        raise ValidationError("Ссылка должна вести на GitHub.")
