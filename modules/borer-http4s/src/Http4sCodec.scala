package com.github.eikek.borer.compats.http4s

import io.bullet.borer.*
import org.http4s.*
import org.typelevel.ci.CIString

trait Http4sCodec:
  given Encoder[Uri] = Encoder.forString.contramap(_.renderString)
  given Decoder[Uri] =
    Decoder.forString.mapEither(s => Uri.fromString(s).left.map(_.message))

  /** Encoded including extensions, e.g. `multipart/form-data; boundary=abc` */
  given Encoder[MediaType] =
    Encoder.forString.contramap(util.Renderer.renderString(_))
  given Decoder[MediaType] =
    Decoder.forString.mapEither(s => MediaType.parse(s).left.map(_.message))

  given Encoder[Status] = Encoder.forInt.contramap(_.code)
  given Decoder[Status] =
    Decoder.forInt.mapEither(n => Status.fromInt(n).left.map(_.message))

  given Encoder[Method] = Encoder.forString.contramap(_.name)
  given Decoder[Method] =
    Decoder.forString.mapEither(s => Method.fromString(s).left.map(_.message))

  given Encoder[HttpVersion] = Encoder.forString.contramap(_.renderString)
  given Decoder[HttpVersion] =
    Decoder.forString.mapEither(s => HttpVersion.fromString(s).left.map(_.message))

  given Encoder[Charset] = Encoder.forString.contramap(_.renderString)
  given Decoder[Charset] =
    Decoder.forString.mapEither(s => Charset.fromString(s).left.map(_.message))

  given Encoder[Uri.Scheme] = Encoder.forString.contramap(_.value)
  given Decoder[Uri.Scheme] =
    Decoder.forString.mapEither(s => Uri.Scheme.fromString(s).left.map(_.message))

  given Encoder[Uri.Path] = Encoder.forString.contramap(_.renderString)
  given Decoder[Uri.Path] = Decoder.forString.map(Uri.Path.unsafeFromString)

  given Encoder[CIString] = Encoder.forString.contramap(_.toString)
  given Decoder[CIString] = Decoder.forString.map(CIString(_))

  /** Encoded as RFC 1123 string, e.g. `Sun, 06 Nov 1994 08:49:37 GMT` */
  given Encoder[HttpDate] = Encoder.forString.contramap(_.renderString)
  given Decoder[HttpDate] =
    Decoder.forString.mapEither(s => HttpDate.fromString(s).left.map(_.message))

object Http4sCodec extends Http4sCodec
