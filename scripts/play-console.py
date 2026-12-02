#!/usr/bin/env python3
"""QuickDash Google Play Console CLI (Android Publisher v3 API)."""

import argparse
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
                frac = rel.get("userFraction")
                frac_str = f" ({int(frac * 100)}%)" if frac is not None else ""
                print(f"  Name: {rel.get('name', '-')} | Status: {rel.get('status')}{frac_str} | VersionCodes: [{codes}]")
    finally:
        service.edits().delete(packageName=PACKAGE_NAME, editId=edit_id).execute()


def cmd_reviews(service, args):
    res = service.reviews().list(packageName=PACKAGE_NAME, maxResults=args.limit).execute()
    reviews = res.get("reviews", [])
    if not reviews:
        print("No Play Store reviews found yet.")
        return
    for r in reviews:
        rid = r.get("reviewId", "")
        author = r.get("authorName", "Anonymous")
        for c in r.get("comments", []):
            uc = c.get("userComment")
            if uc:
                stars = "★" * uc.get("starRating", 0)
                print(f"[{rid}] {stars} ({uc.get('starRating')}/5) by {author} [vCode {uc.get('appVersionCode', '?')}]:")
                print(f"  {uc.get('text', '').strip()}\n")


def cmd_reply(service, args):
    res = service.reviews().reply(
        packageName=PACKAGE_NAME,
        reviewId=args.review_id,
        body={"replyText": args.text},
    ).execute()
    print(f"Replied to review {args.review_id}: {res.get('result', {}).get('replyText', args.text)}")


def cmd_listings(service, args):
    edit = service.edits().insert(body={}, packageName=PACKAGE_NAME).execute()
    edit_id = edit["id"]
    try:
        if args.sync:
            meta_dir = os.path.join(os.path.dirname(os.path.dirname(__file__)), "fastlane", "metadata", "android", args.lang)
            def read_meta(fname):
                p = os.path.join(meta_dir, fname)
                return open(p, encoding="utf-8").read().strip() if os.path.exists(p) else None

            body = {}
            if t := read_meta("title.txt"):
                body["title"] = t
            if s := read_meta("short_description.txt"):
                body["shortDescription"] = s
            if f := read_meta("full_description.txt"):
                body["fullDescription"] = f
            if not body:
                sys.exit(f"No metadata files found in {meta_dir}")

            service.edits().listings().update(
                packageName=PACKAGE_NAME,
                editId=edit_id,
                language=args.lang,
                body=body,
            ).execute()
            service.edits().commit(packageName=PACKAGE_NAME, editId=edit_id).execute()
            print(f"Synced {args.lang} store listing from {meta_dir}")
            edit_id = None
        else:
            res = service.edits().listings().list(packageName=PACKAGE_NAME, editId=edit_id).execute()
            for l in res.get("listings", []):
                print(f"\n=== Listing ({l['language']}) ===")
                print(f"Title: {l.get('title')}")
                print(f"Short: {l.get('shortDescription')}")
                print(f"Full:\n{l.get('fullDescription')}")
    finally:
        if edit_id:
            service.edits().delete(packageName=PACKAGE_NAME, editId=edit_id).execute()


def cmd_promote(service, args):
    edit = service.edits().insert(body={}, packageName=PACKAGE_NAME).execute()
    edit_id = edit["id"]
    track_data = service.edits().tracks().get(packageName=PACKAGE_NAME, editId=edit_id, track=args.from_track).execute()
    releases = track_data.get("releases", [])
    if not releases:
        service.edits().delete(packageName=PACKAGE_NAME, editId=edit_id).execute()
        sys.exit(f"No releases found on track '{args.from_track}'")

    latest = releases[0]
    release_body = {
        "versionCodes": latest["versionCodes"],
        "status": args.status,
    }
    if latest.get("name"):
        release_body["name"] = latest["name"]
    if args.status == "inProgress" and args.fraction is not None:
        release_body["userFraction"] = args.fraction

    service.edits().tracks().update(
        packageName=PACKAGE_NAME,
        editId=edit_id,
        track=args.to_track,
        body={"track": args.to_track, "releases": [release_body]},
    ).execute()
    service.edits().commit(packageName=PACKAGE_NAME, editId=edit_id).execute()
    print(f"Promoted versionCodes={latest['versionCodes']} from '{args.from_track}' to '{args.to_track}' ({args.status})")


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
    if args.status == "inProgress" and args.fraction is not None:
        release_body["userFraction"] = args.fraction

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

    rep = sub.add_parser("reply", help="Reply to a Play Store user review")
    rep.add_argument("review_id")
    rep.add_argument("text")

    lst = sub.add_parser("listings", help="View or sync Play Store listing metadata")
    lst.add_argument("--lang", default="en-US")
    lst.add_argument("--sync", action="store_true", help="Push fastlane/metadata/android/<lang> to Play Console")

    pro = sub.add_parser("promote", help="Promote release between Play Console tracks")
    pro.add_argument("--from-track", required=True, choices=["internal", "alpha", "beta", "production"])
    pro.add_argument("--to-track", required=True, choices=["internal", "alpha", "beta", "production"])
    pro.add_argument("--status", default="completed", choices=["completed", "draft", "halted", "inProgress"])
    pro.add_argument("--fraction", type=float, default=None)

    up = sub.add_parser("upload", help="Upload signed AAB to a Play Console track")
    up.add_argument("--aab", default="app/build/outputs/bundle/playRelease/app-play-release.aab")
    up.add_argument("--track", default="internal", choices=["internal", "alpha", "beta", "production"])
    up.add_argument("--status", default="completed", choices=["completed", "draft", "halted", "inProgress"])
    up.add_argument("--fraction", type=float, default=None)
    up.add_argument("--name", default="6.0.0")
    up.add_argument("--notes", default="")

    args = parser.parse_args()
    service = get_service()
    if args.command == "status":
        cmd_status(service, args)
    elif args.command == "reviews":
        cmd_reviews(service, args)
    elif args.command == "reply":
        cmd_reply(service, args)
    elif args.command == "listings":
        cmd_listings(service, args)
    elif args.command == "promote":
        cmd_promote(service, args)
    elif args.command == "upload":
        cmd_upload(service, args)


if __name__ == "__main__":
    main()
