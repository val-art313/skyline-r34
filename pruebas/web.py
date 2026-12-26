import http.server, os, re
class H(http.server.SimpleHTTPRequestHandler):
    def do_GET(s):
        p = s.translate_path(s.path); r = s.headers.get('Range')
        if r and os.path.isfile(p):
            n = os.path.getsize(p); m = re.match(r'bytes=(\d+)-(\d*)', r); a = int(m[1]); b = int(m[2] or n - 1)
            s.send_response(206); s.send_header('Content-Range', f'bytes {a}-{b}/{n}'); s.send_header('Accept-Ranges', 'bytes'); s.send_header('Content-Length', str(b - a + 1)); s.send_header('Content-Type', s.guess_type(p)); s.end_headers()
            try:
                with open(p, 'rb') as f: f.seek(a); s.wfile.write(f.read(b - a + 1))
            except OSError: pass
        else: super().do_GET()
http.server.ThreadingHTTPServer(('127.0.0.1', 8099), H).serve_forever()
