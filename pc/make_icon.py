import struct, os, sys

def make_ico(path, size=32):
    # BGRA pixels, purple gradient + white house
    rows = []
    for y in range(size):
        row = bytearray()
        for x in range(size):
            t = (x + y) / (2 * size)
            r = int(124 - 70 * t)
            g = int(77 - 40 * t)
            b = int(255 - 90 * t)
            a = 255
            # white house in center
            cx, cy = size / 2, size / 2
            in_roof = abs(x - cx) < (size * 0.30) and (cy - size * 0.28) <= y <= (cy - size * 0.02) and abs(x - cx) <= (y - (cy - size * 0.28)) * 1.1
            in_body = abs(x - cx) < size * 0.22 and (cy - size * 0.02) <= y <= (cy + size * 0.28)
            in_door = abs(x - cx) < size * 0.07 and cy + size * 0.05 <= y <= cy + size * 0.28
            if (in_roof or in_body) and not in_door:
                r = g = b = 255
            row += bytes((b, g, r, a))
        rows.append(bytes(row))
    # BMP DIB bottom-up
    dib_header = struct.pack('<IiiHHIIiiII', 40, size, size * 2, 1, 32, 0, size * size * 4, 0, 0, 0, 0)
    pixels = b''.join(reversed(rows))
    and_mask = b'\x00' * (size * 4)
    image = dib_header + pixels + and_mask
    header = struct.pack('<HHH', 0, 1, 1)
    entry = struct.pack('<BBBBHHII', size, size, 0, 0, 1, 32, len(image), 22)
    with open(path, 'wb') as f:
        f.write(header + entry + image)

if __name__ == '__main__':
    make_ico(sys.argv[1] if len(sys.argv) > 1 else 'pc/icon.ico')
