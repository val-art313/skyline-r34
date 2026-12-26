#!/bin/bash
# Videos, musica e imagenes de prueba en http://127.0.0.1:8099
mkdir -p /tmp/web && cd /tmp/web
ffmpeg -loglevel error -y -f lavfi -i "testsrc2=s=1280x720:r=30:d=90" -f lavfi -i "sine=440:d=90" -filter_complex "[0:v]drawtext=text='%{pts\:hms}':fontsize=90:fontcolor=white:box=1:boxcolor=black@0.6:x=(w-tw)/2:y=h-150[v]" -map "[v]" -map 1:a -c:v libx264 -preset veryfast -g 60 -pix_fmt yuv420p -c:a aac v.mp4
ffmpeg -loglevel error -y -i v.mp4 -t 40 -vf "scale=640:-2,crop=202:360" -c:v libx264 -preset veryfast -c:a copy vertical.mp4
ffmpeg -loglevel error -y -f lavfi -i "sine=330:d=60" -c:a libmp3lame a.mp3; ffmpeg -loglevel error -y -f lavfi -i mandelbrot=s=800x800 -frames:v 1 c.png; ffmpeg -loglevel error -y -i a.mp3 -i c.png -map 0 -map 1 -c copy -disposition:v attached_pic tapa.mp3; ffmpeg -loglevel error -y -f lavfi -i testsrc=s=320x240:r=10:d=3 g.gif
(ffmpeg -loglevel error -re -stream_loop -1 -i v.mp4 -c copy -f hls -hls_time 2 -hls_list_size 6 -hls_flags delete_segments vivo.m3u8 > /dev/null 2>&1 &)
(python3 "$OLDPWD/pruebas/web.py" > /dev/null 2>&1 &)
for i in $(seq 1 20); do curl -sf -o /dev/null http://127.0.0.1:8099/c.png && [ -f vivo.m3u8 ] && break; sleep 1; done; ls -la /tmp/web | head -20
