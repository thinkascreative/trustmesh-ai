from fastapi import FastAPI, UploadFile, File, HTTPException
from PIL import Image, UnidentifiedImageError
import imagehash, io, hashlib

app = FastAPI(title="TRUSTMESH AI Utility", version="0.1.0")

@app.get("/health")
def health():
    return {"status": "ok", "service": "trustmesh-ai-utility"}

@app.post("/v1/image/fingerprint")
async def fingerprint(file: UploadFile = File(...)):
    raw = await file.read(25 * 1024 * 1024 + 1)
    if len(raw) > 25 * 1024 * 1024:
        raise HTTPException(413, "Image exceeds 25 MiB limit")
    try:
        with Image.open(io.BytesIO(raw)) as im:
            im.verify()
        with Image.open(io.BytesIO(raw)) as im:
            return {"sha256": hashlib.sha256(raw).hexdigest(),
                    "perceptual_hash": str(imagehash.phash(im.convert("RGB"))),
                    "width": im.width, "height": im.height, "format": im.format}
    except (UnidentifiedImageError, OSError):
        raise HTTPException(415, "Unsupported or invalid image")
