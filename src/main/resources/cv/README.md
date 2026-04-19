# CV directory

Drop your CV PDF here as `my-cv.pdf` (or update `cv-bot.cv-resource` in
`application.yml` to point to a different filename).

The app ingests this PDF at startup via `CvIngestionService`, splits it into
chunks, embeds them with the local transformers embedding model, and loads
them into the in-memory vector store.

A text-based PDF works out of the box. If your CV is a scanned image, run it
through OCR first (e.g. `ocrmypdf input.pdf my-cv.pdf`) before dropping it here.
