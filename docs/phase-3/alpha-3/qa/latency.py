"""Loopback only. Each direction delays delivery without sleeping between packets."""
import asyncio
from pathlib import Path
import sys

control = Path(sys.argv[1])


async def forward(src, dst):
    loop = asyncio.get_running_loop()
    last = 0
    try:
        while data := await src.read(65536):
            delay = int(control.read_text().strip())
            last = max(last, loop.time() + delay / 2000)
            loop.call_at(last, dst.write, data)
        await asyncio.sleep(max(0, last - loop.time()))
    finally:
        dst.close()


async def proxy(src, dst):
    incoming, outgoing = await asyncio.open_connection('127.0.0.1', 25644)
    await asyncio.gather(forward(src, outgoing), forward(incoming, dst))


async def main():
    server = await asyncio.start_server(proxy, '127.0.0.1', 25645)
    async with server:
        await server.serve_forever()


asyncio.run(main())
