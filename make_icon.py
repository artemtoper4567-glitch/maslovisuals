from PIL import Image, ImageDraw

def build_oil_icon(path: str = "maslo.ico") -> None:
    size = 256
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    d.rounded_rectangle((12, 12, 244, 244), radius=52, fill="#FFFFFF", outline="#15803D", width=12)
    d.rounded_rectangle((96, 34, 160, 62), radius=10, fill="#15803D")
    d.rounded_rectangle((104, 60, 152, 86), radius=6, fill="#DCFCE7", outline="#15803D", width=6)
    d.rounded_rectangle((68, 84, 188, 212), radius=34, fill="#F0FDF4", outline="#15803D", width=9)
    d.rounded_rectangle((78, 124, 178, 202), radius=24, fill="#22C55E")
    d.rounded_rectangle((88, 138, 168, 178), radius=12, fill="#FFFFFF")
    d.polygon([(128, 144), (114, 166), (142, 166)], fill="#16A34A")
    d.ellipse((114, 158, 142, 174), fill="#16A34A")

    img.save(path, format="ICO", sizes=[(256, 256), (128, 128), (64, 64), (32, 32), (16, 16)])

if __name__ == "__main__":
    build_oil_icon()
