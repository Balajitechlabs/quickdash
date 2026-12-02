#!/usr/bin/env python3
"""QuickDash Google Play Console CLI (Android Publisher v3 API)."""

import argparse
import json
import os
import sys
from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload

PACKAGE_NAME = "com.balajitechlabs.quickdash"
SCOPES = ["https://www.googleapis.com/auth/androidpublisher"]


def get_service():
    creds_path = os.environ.get("QD_PLAY_SA_PATH")
    if not creds_path or not os.path.exists(creds_path):
        sys.exit("Error: QD_PLAY_SA_PATH is not set or file does not exist.")
    creds = service_account.Credentials.from_service_account_file(creds_path, scopes=SCOPES)
    return build("androidpublisher", "v3", credentials=creds, cache_discovery=False)


def cmd_status(service, _args):
    edit = service.edits().insert(body={}, packageName=PACKAGE_NAME).execute()
    edit_id = edit["id"]
    try:
        tracks = service.edits().tracks().list(packageName=PACKAGE_NAME, editId=edit_id).execute()
        for t in tracks.get("tracks", []):
            print(f"\n=== Track: {t['track']} ===")
            for rel in t.get("releases", []):
                codes = ", ".join(str(c) for c in rel.get("versionCodes", []))
                print(f"  Name: {rel.get('name', '-')} | Status: {rel.get('status')} | VersionCodes: [{codes}]")
    finally:
        service.edits().delete(packageName=PACKAGE_NAME, editId=edit_id).execute()


def cmd_reviews(service, args):
    res = service.reviews().list(packageName=PACKAGE_NAME, maxResults=args.limit).execute()
    reviews = res.get("reviews", [])
    if not reviews:
        print("No Play Store reviews found yet.")
        return
    for r in reviews:
        author = r.get("authorName", "Anonymous")
        for c in r.get("comments", []):
            uc = c.get("userComment")
            if uc:
                stars = "★" * uc.get("starRating", 0)
                print(f"{stars} ({uc.get('starRating')}/5) by {author} [vCode {uc.get('appVersionCode', '?')}]:")
                print(f"  {uc.get('text', '').strip()}\n")


def cmd_upload(service, args):
    if not os.path.exists(args.aab):
        sys.exit(f"Error: AAB not found at {args.aab}")

    edit = service.edits().insert(body={}, packageName=PACKAGE_NAME).execute()
    edit_id = edit["id"]
    print(f"Created Play Console edit: {edit_id}")

    media = MediaFileUpload(args.aab, mimetype="application/octet-stream", resumable=True)
    bundle = service.edits().bundles().upload(
        packageName=PACKAGE_NAME,
        editId=edit_id,
        media_body=media,
    ).execute()
    version_code = bundle["versionCode"]
    print(f"Uploaded AAB: versionCode={version_code}")

    release_body = {
        "versionCodes": [str(version_code)],
        "status": args.status,
    }
    if args.name:
        release_body["name"] = args.name
    if args.notes:
        release_body["releaseNotes"] = [{"language": "en-US", "text": args.notes}]

    service.edits().tracks().update(
        packageName=PACKAGE_NAME,
        editId=edit_id,
        track=args.track,
        body={"track": args.track, "releases": [release_body]},
    ).execute()
    print(f"Assigned versionCode={version_code} to track '{args.track}' ({args.status})")

    committed = service.edits().commit(packageName=PACKAGE_NAME, editId=edit_id).execute()
    print(f"Committed Play Console edit: {committed['id']}")


def main():
    parser = argparse.ArgumentParser(description="QuickDash Play Console CLI")
    sub = parser.add_subparsers(dest="command", required=True)

    sub.add_parser("status", help="Show current Play Console tracks and version codes")

    rev = sub.add_parser("reviews", help="Fetch recent Play Store user reviews")
    rev.add_argument("--limit", type=int, default=20)

    up = sub.add_parser("upload", help="Upload signed AAB to a Play Console track")
    up.add_argument("--aab", default="app/build/outputs/bundle/playRelease/app-play-release.aab")
    up.add_argument("--track", default="internal", choices=["internal", "alpha", "beta", "production"])
    up.add_argument("--status", default="completed", choices=["completed", "draft", "halted", "inProgress"])
    up.add_argument("--name", default="6.0.0")
    up.add_argument("--notes", default="")

    args = parser.parse_args()
    service = get_service()
    if args.command == "status":
        cmd_status(service, args)
    elif args.command == "reviews":
        cmd_reviews(service, args)
    elif args.command == "upload":
        cmd_upload(service, args)


if __name__ == "__main__":
    main()
