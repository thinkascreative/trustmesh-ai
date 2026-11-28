from fastapi.testclient import TestClient
from app.main import app
client = TestClient(app)
def test_health():
    assert client.get('/health').json()['status'] == 'ok'
def test_rejects_non_image():
    r = client.post('/v1/image/fingerprint', files={'file':('bad.txt', b'not an image')})
    assert r.status_code == 415
