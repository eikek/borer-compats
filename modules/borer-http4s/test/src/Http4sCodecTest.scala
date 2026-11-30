package com.github.eikek.borer.compats.http4s

import com.github.eikek.borer.compats.http4s.Http4sCodec.given
import io.bullet.borer.*
import munit.*
import org.http4s.*
import org.typelevel.ci.CIString

class Http4sCodecTest extends FunSuite:

  def roundTrip[A: Encoder: Decoder](name: String, values: A*)(using Location): Unit =
    test(s"round-trip $name (json)"):
      values.foreach { a =>
        val bytes = Json.encode(a).toByteArray
        assertEquals(Json.decode(bytes).to[A].value, a)
      }
    test(s"round-trip $name (cbor)"):
      values.foreach { a =>
        val bytes = Cbor.encode(a).toByteArray
        assertEquals(Cbor.decode(bytes).to[A].value, a)
      }

  roundTrip[Uri](
    "Uri",
    Uri.unsafeFromString("https://example.com:8080/a/b?q=1&r=x%20y#frag"),
    Uri.unsafeFromString("/relative/path")
  )
  roundTrip[MediaType](
    "MediaType",
    MediaType.application.json,
    MediaType.text.plain,
    MediaType.image.png,
    MediaType.multipart.`form-data`.withExtensions(Map("boundary" -> "abc123")),
    MediaType.text.plain.withExtensions(Map("format" -> "flowed", "note" -> "a b;c"))
  )

  test("MediaType extensions are encoded"):
    val mt = MediaType.multipart.`form-data`.withExtensions(Map("boundary" -> "abc123"))
    val str = Json.decode(Json.encode(mt).toByteArray).to[String].value
    assertEquals(str, "multipart/form-data; boundary=\"abc123\"")

  roundTrip[Status]("Status", Status.Ok, Status.NotFound, Status.InternalServerError)
  roundTrip[Method](
    "Method",
    Method.GET,
    Method.POST,
    Method.DELETE,
    Method.fromString("CUSTOM").fold(throw _, identity)
  )
  roundTrip[HttpVersion](
    "HttpVersion",
    HttpVersion.`HTTP/1.0`,
    HttpVersion.`HTTP/1.1`,
    HttpVersion.`HTTP/2`
  )
  roundTrip[Charset]("Charset", Charset.`UTF-8`, Charset.`ISO-8859-1`, Charset.`US-ASCII`)
  roundTrip[Uri.Scheme]("Uri.Scheme", Uri.Scheme.http, Uri.Scheme.https)
  roundTrip[Uri.Path](
    "Uri.Path",
    Uri.Path.empty,
    Uri.Path.Root,
    Uri.Path.unsafeFromString("/a/b%20c/"),
    Uri.Path.unsafeFromString("relative/x")
  )
  roundTrip[CIString]("CIString", CIString("Content-Type"), CIString(""))
  roundTrip[HttpDate](
    "HttpDate",
    HttpDate.Epoch,
    HttpDate.unsafeFromEpochSecond(784111777L)
  )

  test("HttpDate is encoded as RFC 1123 string"):
    val json = Json.encode(HttpDate.unsafeFromEpochSecond(784111777L)).toUtf8String
    assertEquals(json, "\"Sun, 06 Nov 1994 08:49:37 GMT\"")

  test("CIString keeps original casing"):
    assertEquals(Json.encode(CIString("X-Foo")).toUtf8String, "\"X-Foo\"")

  test("decoding invalid values fails"):
    assert(Json.decode("\"not a method\"".getBytes).to[Method].valueEither.isLeft)
    assert(Json.decode("\"HTTP/x\"".getBytes).to[HttpVersion].valueEither.isLeft)
    assert(Json.decode("\"no-such-charset\"".getBytes).to[Charset].valueEither.isLeft)
    assert(Json.decode("\"1:bad\"".getBytes).to[Uri.Scheme].valueEither.isLeft)
    assert(Json.decode("\"yesterday\"".getBytes).to[HttpDate].valueEither.isLeft)
    assert(Json.decode("999".getBytes).to[Status].valueEither.isLeft)
