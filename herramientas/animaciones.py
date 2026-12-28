#!/usr/bin/env python3
"""
Genera app/src/main/assets/animaciones.json (las animaciones de los ejercicios) y, con --vista DIR,
dibuja cada postura en PNG para revisarlas sin el móvil.

Sistema de coordenadas: x hacia la derecha (el muñeco mira a la derecha), y hacia abajo, suelo en y=98.
Ángulos en grados: 0 = hacia abajo, 90 = hacia delante (derecha), 180 = hacia arriba, -90 = hacia atrás.
Cada postura da la cadera, el ángulo del tronco y adónde van los tobillos y las manos; rodillas y codos
se calculan solos (cinemática inversa), así los huesos nunca cambian de largo.
La app (data/Animacion.kt) repite exactamente estos cálculos.
"""
import json, math, sys, os

TRONCO, CUELLO, CABEZA = 30, 4, 6
BRAZO, ANTEBRAZO, MUSLO, PIERNA, PIE = 16, 15, 23, 22, 8
SUELO = 98
TOB = 96            # altura del tobillo de pie
CAD = TOB - MUSLO - PIERNA  # 51: cadera de pie


def d(a):
    r = math.radians(a)
    return (math.sin(r), math.cos(r))


def ang(v):
    return math.degrees(math.atan2(v[0], v[1]))


def add(a, b, k=1.0):
    return (a[0] + b[0] * k, a[1] + b[1] * k)


def sub(a, b):
    return (a[0] - b[0], a[1] - b[1])


def lerp(a, b, f):
    return (a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f)


def dist(a, b):
    return math.hypot(a[0] - b[0], a[1] - b[1])


PREFS = {"adelante": (1, 0), "atras": (-1, 0), "arriba": (0, -1), "abajo": (0, 1)}


def ik(raiz, obj, l1, l2, pref):
    dx, dy = sub(obj, raiz)
    dd = math.hypot(dx, dy)
    if dd < 1e-6:
        dd, dx, dy = 1e-6, 0.0, 1e-6
    u = (dx / dd, dy / dd)
    if dd >= l1 + l2:
        return add(raiz, u, l1), add(raiz, u, l1 + l2)
    dd = max(dd, abs(l1 - l2) + 1e-3)
    a = (l1 * l1 - l2 * l2 + dd * dd) / (2 * dd)
    h = math.sqrt(max(0.0, l1 * l1 - a * a))
    base = add(raiz, u, a)
    n = (-u[1], u[0])
    c1, c2 = add(base, n, h), add(base, n, -h)
    medio = c1 if (n[0] * pref[0] + n[1] * pref[1]) >= 0 else c2
    return medio, obj


def puntos_ref(c, t):
    """Puntos de referencia del cuerpo para colocar manos y cargas."""
    hombro = add(c, d(t), TRONCO)
    return {
        "hombro": hombro,
        "cadera": c,
        "espalda": add(add(hombro, d(t + 180), 2), d(t + 90), 3),  # barra apoyada en la espalda
        "pecho": add(add(hombro, d(t + 180), 3), d(t - 90), 4),    # delante de la clavícula
        "cabeza": add(hombro, d(t), CUELLO + CABEZA),
        "sobrecadera": add(c, d(t - 90), 4),                        # barra sobre la cadera (hip thrust)
    }


def resolver(spec, refs):
    if isinstance(spec, dict):
        base = refs[spec["a"]]
        dd = spec.get("d", [0, 0])
        return (base[0] + dd[0], base[1] + dd[1])
    return (spec[0], spec[1])


def esqueleto(anim, pa, pb, f):
    """Postura interpolada entre pa y pb (f de 0 a 1)."""
    c = lerp(pa["c"], pb["c"], f)
    t = pa["t"] + (pb["t"] - pa["t"]) * f
    refs = puntos_ref(c, t)
    hombro = refs["hombro"]

    def nombre_pref(pose, clave, defecto):
        # rod2/codo2 (extremidad del fondo) heredan de rod/codo si no se dan
        for k in ([clave] if not clave.endswith("2") else [clave, clave[:-1]]):
            if k in pose:
                return pose[k]
            if k in anim:
                return anim[k]
        return defecto

    def pref(clave, defecto):
        return lerp(PREFS[nombre_pref(pa, clave, defecto)], PREFS[nombre_pref(pb, clave, defecto)], f)

    def obj(clave, base):
        sa = pa[clave] if clave in pa else pa[base]
        sb = pb[clave] if clave in pb else pb[base]
        return lerp(resolver(sa, refs), resolver(sb, refs), f)

    p, p2 = obj("p", "p"), obj("p2", "p")
    m, m2 = obj("m", "m"), obj("m2", "m")
    rodilla, tobillo = ik(c, p, MUSLO, PIERNA, pref("rod", "adelante"))
    rodilla2, tobillo2 = ik(c, p2, MUSLO, PIERNA, pref("rod2", "adelante"))
    codo_, mano = ik(hombro, m, BRAZO, ANTEBRAZO, pref("codo", "abajo"))
    codo2_, mano2 = ik(hombro, m2, BRAZO, ANTEBRAZO, pref("codo2", "abajo"))

    def num(pose, clave, base, defecto):
        return pose.get(clave, pose.get(base, defecto))

    pt = num(pa, "pt", "pt", 90) + (num(pb, "pt", "pt", 90) - num(pa, "pt", "pt", 90)) * f
    pt2 = num(pa, "pt2", "pt", 90) + (num(pb, "pt2", "pt", 90) - num(pa, "pt2", "pt", 90)) * f
    return {
        "cadera": c, "hombro": hombro, "cabeza": refs["cabeza"], "refs": refs,
        "rodilla": rodilla, "tobillo": tobillo, "punta": add(tobillo, d(pt), PIE),
        "rodilla2": rodilla2, "tobillo2": tobillo2, "punta2": add(tobillo2, d(pt2), PIE),
        "codo": codo_, "mano": mano, "codo2": codo2_, "mano2": mano2,
    }


# ---------------------------------------------------------------- ayudas para diseñar posturas

def P(c, t, p=None, m=None, **kw):
    pose = {"c": [round(c[0], 2), round(c[1], 2)], "t": round(t, 2)}
    if p is not None:
        pose["p"] = list(p) if not isinstance(p, dict) else p
    if m is not None:
        pose["m"] = list(m) if not isinstance(m, dict) else m
    for k, v in kw.items():
        pose[k] = [round(v[0], 2), round(v[1], 2)] if isinstance(v, tuple) else v
    return pose


def H(dx=0, dy=0):
    return {"a": "hombro", "d": [dx, dy]}


def R(nombre, dx=0, dy=0):
    return {"a": nombre, "d": [dx, dy]}


def recto(tobillo, hombro):
    """Cuerpo recto (plancha) de tobillo a hombro: devuelve cadera y ángulo del tronco."""
    v = sub(hombro, tobillo)
    largo = math.hypot(*v)
    u = (v[0] / largo, v[1] / largo)
    cadera = add(tobillo, u, MUSLO + PIERNA)
    return cadera, ang(u)


def hombro_sobre(tobillo, largo_x_altura):
    """Hombro a una altura dada con el cuerpo recto desde el tobillo."""
    y = largo_x_altura
    dy = y - tobillo[1]
    dx = math.sqrt(max(0.0, (TRONCO + MUSLO + PIERNA) ** 2 - dy * dy))
    return (tobillo[0] + dx, y)


ANIM = {}


def anim(nombre, poses, objetos=None, carga=None, suelo=True, **kw):
    a = {"poses": poses}
    if objetos:
        a["objetos"] = objetos
    if carga:
        a["carga"] = carga
    if not suelo:
        a["suelo"] = False
    a.update(kw)
    ANIM[nombre] = a


DE_PIE = (60, CAD)
PIES = (60, TOB)

# ---------------------------------------------------------------- pierna

def rack(x=30, x2=92, arriba=-12, gancho=None, seguro=None):
    o = {"t": "rack", "x": x, "x2": x2, "arriba": arriba}
    if gancho is not None:
        o["gancho"] = round(gancho, 1)
    if seguro is not None:
        o["seguro"] = round(seguro, 1)
    return o


def barra_espalda(c, t):
    return puntos_ref(c, t)["espalda"]


# Sentadilla con barra dentro del rack
s_arriba = P(DE_PIE, 180, PIES, R("espalda", 1, 1), codo="atras")
s_abajo = P((46, 75), 140, PIES, R("espalda", 1, 1), codo="atras")
anim("sentadilla_barra", [s_arriba, s_abajo],
     [rack(gancho=barra_espalda(DE_PIE, 180)[1] + 2.5, seguro=barra_espalda((46, 75), 140)[1] + 4)],
     [{"t": "barra", "en": "espalda"}])

anim("sentadilla_frontal", [P(DE_PIE, 180, PIES, R("pecho", 2, -1), codo="adelante"),
                            P((47, 76), 155, PIES, R("pecho", 2, -1), codo="adelante")],
     [rack(gancho=puntos_ref(DE_PIE, 180)["pecho"][1] + 2.5, seguro=puntos_ref((47, 76), 155)["pecho"][1] + 4)],
     [{"t": "barra", "en": "pecho"}])

anim("sentadilla_goblet", [P(DE_PIE, 180, PIES, R("pecho", 4, 3)), P((48, 77), 150, PIES, R("pecho", 4, 3))],
     carga=[{"t": "kettlebell"}])

anim("sentadilla_aire", [P(DE_PIE, 180, PIES, H(30, 2)), P((46, 76), 145, PIES, H(30, 0))])

anim("gemelos_barra", [P(DE_PIE, 180, PIES, R("espalda", 1, 1), codo="atras"),
                       P((60, CAD - 5), 180, (60, TOB - 5), R("espalda", 1, 1), codo="atras", pt=52)],
     [rack(gancho=barra_espalda(DE_PIE, 180)[1] + 2.5)], [{"t": "barra", "en": "espalda"}])

anim("gemelos_pie", [P(DE_PIE, 180, PIES, H(1, 31)), P((60, CAD - 5), 180, (60, TOB - 5), H(1, 31), pt=52)],
     carga=[{"t": "mancuerna"}])

# Zancadas: de pie, paso adelante, de pie, paso con la otra (la otra pierna se dibuja más tenue)
def zancada(carga_m, carga, hombre_m=None, extra=None):
    m = carga_m
    de_pie = P(DE_PIE, 180, PIES, m)
    abajo = P((57, 72), 180, (78, TOB), m, p2=(34, 94), pt2=40, rod2="abajo")
    abajo2 = P((57, 72), 180, (34, 94), m, p2=(78, TOB), pt=40, rod="abajo", rod2="adelante")
    return [de_pie, abajo, de_pie, abajo2]


anim("zancada_mancuernas", zancada(H(1, 31), None), carga=[{"t": "mancuerna"}])
anim("zancada_barra", zancada(R("espalda", 1, 1), None), carga=[{"t": "barra", "en": "espalda"}], codo="atras")
anim("zancada_libre", zancada(R("cadera", 6, -2), None))

anim("sentadilla_bulgara", [P((63, 52), 178, (74, TOB), H(1, 31), p2=(34, 71), pt2=-95, rod2="abajo"),
                            P((58, 72), 172, (74, TOB), H(1, 31), p2=(34, 71), pt2=-95, rod2="abajo")],
     [{"t": "banco", "x": 10, "x2": 38, "y": 74}], [{"t": "mancuerna"}])

# Peso muerto desde el suelo
pm_abajo = P((41, 68), 110, (61, TOB), (69, 90))
pm_arriba = P(DE_PIE, 180, PIES, (62, 52))
anim("peso_muerto", [pm_abajo, pm_arriba], carga=[{"t": "barra", "en": "mano"}], dur=1.1)

# Peso muerto desde los seguros del rack (rack pull)
rp_abajo = P((50, 62), 150, PIES, (66, 64))
anim("rack_pull", [rp_abajo, P(DE_PIE, 180, PIES, (62, 52))], [rack(seguro=64 + 2.5)], [{"t": "barra", "en": "mano"}])

# Peso muerto rumano
rum_abajo = P((44, 56), 108, (60, TOB), (69, 80))
anim("peso_muerto_rumano", [P(DE_PIE, 180, PIES, (62, 52)), rum_abajo], carga=[{"t": "barra", "en": "mano"}])
anim("rumano_mancuernas", [P(DE_PIE, 180, PIES, (62, 52)), rum_abajo], carga=[{"t": "mancuerna"}])

anim("buenos_dias", [P(DE_PIE, 180, PIES, R("espalda", 1, 1), codo="atras"),
                     P((47, 55), 102, (60, TOB), R("espalda", 0, 0), codo="abajo")],
     carga=[{"t": "barra", "en": "espalda"}])

anim("swing_kettlebell", [P((45, 58), 118, (60, TOB), (58, 84)), P(DE_PIE, 180, PIES, H(31, 0))],
     carga=[{"t": "kettlebell"}], dur=0.7)

# Hip thrust: hombros en el banco, barra sobre la cadera
ht_arriba = P((68, 74), -90, (80, TOB), R("sobrecadera", 0, 0), rod="arriba")
ht_abajo = P((63, 90), -122, (80, TOB), R("sobrecadera", 0, 0), rod="arriba")
anim("hip_thrust", [ht_abajo, ht_arriba], [{"t": "banco", "x": 14, "x2": 40, "y": 76}],
     [{"t": "barra", "en": "sobrecadera"}])

pg_c1, pg_t1 = (64, 93), -86
pg_c2, pg_t2 = (64, 84), -71
anim("puente_gluteo", [P(pg_c1, pg_t1, (80, TOB), (65, 95), rod="arriba", codo="arriba"),
                       P(pg_c2, pg_t2, (80, TOB), (65, 95), rod="arriba", codo="arriba")])

# Nórdico: rodillas en el suelo, el cuerpo cae recto hacia delante
def nordico(inclinacion):
    rodilla = (52, 93)
    u = d(180 - inclinacion)  # hacia arriba inclinado adelante
    cadera = add(rodilla, u, MUSLO)
    return P(cadera, 180 - inclinacion, (30, 94), H(8, 10), rod="abajo", pt=-150)


anim("nordico", [nordico(0), nordico(55)], dur=1.4)

# Prensa: respaldo inclinado, los pies empujan la plataforma
anim("prensa", [P((50, 80), -132, (72, 52), H(8, 14), rod="arriba", pt=150),
                P((50, 80), -132, (80, 45), H(8, 14), rod="arriba", pt=150)],
     [{"t": "linea", "a": [52, 84], "b": [22, 54], "g": 4}, {"t": "linea", "a": [44, 84], "b": [64, 84], "g": 4}],
     [{"t": "plataforma", "ang": 135}])

# Extensión de cuádriceps
anim("extension_cuadriceps", [P((55, 70), 176, (79, 93), H(6, 22), rod="arriba"),
                              P((55, 70), 176, (100, 69), H(6, 22), rod="arriba")],
     [{"t": "rect", "x": 40, "y": 72, "w": 40, "h": 4}, {"t": "linea", "a": [41, 72], "b": [36, 36], "g": 4}],
     [{"t": "rodillo"}])

# Curl femoral tumbado (boca abajo en el banco, cabeza a la derecha)
anim("curl_femoral_tumbado", [P((58, 71), 90, (13, 71), (98, 74), rod="abajo", pt=180, codo="atras"),
                              P((58, 71), 90, (36, 50), (98, 74), rod="abajo", pt=-90, codo="atras")],
     [{"t": "banco", "x": 30, "x2": 105, "y": 75}], [{"t": "rodillo"}])

# ---------------------------------------------------------------- pecho y tríceps tumbado

BANCO_PLANO = {"t": "banco", "x": 28, "x2": 96, "y": 76}
TUMBADO_C, TUMBADO_T = (72, 72), -90
HOMBRO_TUMBADO = add(TUMBADO_C, d(TUMBADO_T), TRONCO)  # (42, 72)


def press_tumbado(c, t, arriba_dy=-29, abajo_dy=-2, abajo_dx=9, dx=2, extra_objs=None, carga=None, nombre=None, codo="abajo", rack_=True):
    h = add(c, d(t), TRONCO)
    arriba = (h[0] + dx, h[1] + arriba_dy)
    abajo = (h[0] + abajo_dx, h[1] + abajo_dy)
    objs = [dict(BANCO_PLANO)] + (extra_objs or [])
    if rack_:
        objs.insert(0, rack(x=h[0] - 12, x2=h[0] + 14, arriba=h[1] - 50, gancho=arriba[1] + 2.5, seguro=abajo[1] + 5))
    anim(nombre, [P(c, t, (90, TOB), arriba, rod="arriba", codo=codo), P(c, t, (90, TOB), abajo, rod="arriba", codo=codo)],
         objs, carga)


press_tumbado(TUMBADO_C, TUMBADO_T, carga=[{"t": "barra", "en": "mano"}], nombre="press_banca")
press_tumbado(TUMBADO_C, TUMBADO_T, carga=[{"t": "mancuerna"}], nombre="press_mancuernas", rack_=False)

INCL_C, INCL_T = (70, 72), -122
RESPALDO = {"t": "linea", "a": [72, 76], "b": [40, 56], "g": 4}
press_tumbado(INCL_C, INCL_T, arriba_dy=-29, abajo_dy=-4, abajo_dx=12, dx=4, extra_objs=[RESPALDO],
              carga=[{"t": "barra", "en": "mano"}], nombre="press_inclinado_barra")
press_tumbado(INCL_C, INCL_T, arriba_dy=-29, abajo_dy=-4, abajo_dx=12, dx=4, extra_objs=[RESPALDO],
              carga=[{"t": "mancuerna"}], nombre="press_inclinado_mancuernas", rack_=False)

# Press francés: codos arriba, las manos bajan hacia la frente
anim("press_frances", [P(TUMBADO_C, TUMBADO_T, (90, TOB), (HOMBRO_TUMBADO[0] + 1, HOMBRO_TUMBADO[1] - 30), rod="arriba", codo="arriba"),
                       P(TUMBADO_C, TUMBADO_T, (90, TOB), (HOMBRO_TUMBADO[0] - 9, HOMBRO_TUMBADO[1] - 9), rod="arriba", codo="arriba")],
     [dict(BANCO_PLANO)], [{"t": "barra", "en": "mano"}])

# Flexiones: cuerpo recto pivotando en los pies, manos fijas
F_TOB = (14, 91)
f_arriba_h = hombro_sobre(F_TOB, 64)
f_abajo_h = hombro_sobre(F_TOB, 85)
fc1, ft1 = recto(F_TOB, f_arriba_h)
fc2, ft2 = recto(F_TOB, f_abajo_h)
MANOS_F = (f_arriba_h[0] + 1, 95)
anim("flexiones", [P(fc1, ft1, F_TOB, MANOS_F, pt=15, codo="arriba"), P(fc2, ft2, F_TOB, MANOS_F, pt=15, codo="arriba")])

# Plancha sobre antebrazos (respiración suave)
pl_h = hombro_sobre(F_TOB, 82)
plc, plt = recto(F_TOB, pl_h)
anim("plancha", [P(plc, plt, F_TOB, (pl_h[0] + 12, 95), pt=15, codo="abajo"),
                 P((plc[0], plc[1] - 1.2), plt, F_TOB, (pl_h[0] + 12, 95), pt=15, codo="abajo")], dur=1.6)

# Fondos en paralelas (sin suelo: estás colgado de los brazos)
anim("fondos", [P((58, 40), 178, (46, 76), (61, 41), rod="atras", codo="atras", pt=60),
                P((60, 56), 164, (48, 92), (61, 41), rod="atras", codo="atras", pt=60)],
     [{"t": "linea", "a": [48, 42.5], "b": [80, 42.5], "g": 3}, {"t": "linea", "a": [74, 42.5], "b": [74, 105], "g": 3}],
     suelo=False)

anim("fondos_banco", [P((44, 74), 180, (88, TOB), (36, 74), rod="arriba", codo="atras"),
                      P((45, 88), 176, (88, TOB), (36, 74), rod="arriba", codo="atras")],
     [{"t": "banco", "x": 8, "x2": 38, "y": 76}])

# ---------------------------------------------------------------- espalda

BARRA_ALTA = (60, -30)


def dominada(pref_codo="abajo"):
    colgado = P((60, BARRA_ALTA[1] + 61), 180, (52, BARRA_ALTA[1] + 102), BARRA_ALTA, rod="atras", pt=60, codo=pref_codo)
    arriba = P((60, BARRA_ALTA[1] + 44), 176, (52, BARRA_ALTA[1] + 85), BARRA_ALTA, rod="atras", pt=60, codo=pref_codo)
    return [colgado, arriba]


RACK_ALTO = rack(x=36, x2=84, arriba=BARRA_ALTA[1] - 2)
anim("dominadas", dominada(), [RACK_ALTO, {"t": "barrafija", "x": BARRA_ALTA[0], "y": BARRA_ALTA[1]}], suelo=False, dur=1.0)
anim("colgado_barra", [dominada()[0], P((60, BARRA_ALTA[1] + 60.5), 180, (52, BARRA_ALTA[1] + 101.5), BARRA_ALTA, rod="atras", pt=60)],
     [RACK_ALTO, {"t": "barrafija", "x": BARRA_ALTA[0], "y": BARRA_ALTA[1]}], suelo=False, dur=1.6)
anim("elevaciones_piernas", [P((60, BARRA_ALTA[1] + 61), 180, (59, BARRA_ALTA[1] + 106), BARRA_ALTA),
                             P((60, BARRA_ALTA[1] + 61), 184, (104, BARRA_ALTA[1] + 58), BARRA_ALTA, pt=160)],
     [RACK_ALTO, {"t": "barrafija", "x": BARRA_ALTA[0], "y": BARRA_ALTA[1]}], suelo=False)

# Remo invertido: cuerpo recto colgado de la barra baja del rack, talones en el suelo
RI_BARRA = (40, 60)
RI_TOB = (114, 95)


def remo_inv(hombro):
    c, t = recto(RI_TOB, hombro)
    return P(c, t, RI_TOB, RI_BARRA, pt=-170, codo="abajo")


anim("remo_invertido", [remo_inv((41, 91)), remo_inv((44, 69))],
     [rack(x=28, x2=58, arriba=-10, seguro=RI_BARRA[1] + 2.5)], [{"t": "barra", "en": "mano"}])

# Remo con TRX: cuerpo recto inclinado hacia atrás, pies delante, cintas colgadas de un punto alto
TRX_ANCLA, TRX_TOB = (112, -25), (88, 95)


def remo_trx(grados, mano):
    hombro = add(TRX_TOB, d(180 + grados), TRONCO + MUSLO + PIERNA)  # hacia arriba y atrás
    c, t = recto(TRX_TOB, hombro)
    m = mano if mano else add(hombro, (lambda v: (v[0] / math.hypot(*v) * 30.9, v[1] / math.hypot(*v) * 30.9))(sub(TRX_ANCLA, hombro)))
    return P(c, t, TRX_TOB, (round(m[0], 2), round(m[1], 2)), pt=150, codo="abajo")


_trx_arriba_h = add(TRX_TOB, d(180 + 22), TRONCO + MUSLO + PIERNA)
_trx_medio_h = add(TRX_TOB, d(180 + 32), TRONCO + MUSLO + PIERNA)
anim("remo_trx", [remo_trx(42, None), remo_trx(32, add(_trx_medio_h, (20, -12))), remo_trx(22, add(_trx_arriba_h, (11, -3)))],
     carga=[{"t": "cable", "de": list(TRX_ANCLA)}], vuelta=True, dur=0.5)

anim("remo_barra", [P((47, 56), 118, (60, TOB), (74, 75)), P((47, 56), 118, (60, TOB), (62, 61), codo="arriba")],
     carga=[{"t": "barra", "en": "mano"}])

anim("remo_mancuerna", [P((48, 60), 95, (40, TOB), (80, 90), p2=(84, 70), m2=(86, 72), rod2="abajo", pt2=-90, codo2="atras"),
                        P((48, 60), 95, (40, TOB), (66, 66), p2=(84, 70), m2=(86, 72), rod2="abajo", pt2=-90, codo="arriba", codo2="atras")],
     [{"t": "banco", "x": 62, "x2": 104, "y": 72}], [{"t": "mancuerna", "solo": 1}])

anim("remo_t", [P((48, 58), 132, (60, TOB), (77, 82)), P((48, 58), 132, (60, TOB), (67, 66), codo="arriba")],
     carga=[{"t": "palanca", "de": [10, 95]}])

anim("jalon", [P((60, 68), 172, (86, TOB), H(5, -30)), P((60, 68), 168, (86, TOB), H(7, -4), codo="abajo")],
     [{"t": "rect", "x": 42, "y": 70, "w": 30, "h": 4}, {"t": "rect", "x": 74, "y": 52, "w": 10, "h": 7}],
     [{"t": "cable", "de": [68, -20]}])

anim("remo_polea", [P((52, 80), 176, (96, 84), H(31, 2), rod="arriba"), P((52, 80), 170, (96, 84), H(10, 18), rod="arriba", codo="atras")],
     [{"t": "rect", "x": 34, "y": 82, "w": 34, "h": 4}, {"t": "rect", "x": 98, "y": 74, "w": 4, "h": 20}],
     [{"t": "cable", "de": [118, 78]}])

anim("face_pull", [P(DE_PIE, 180, PIES, H(30, 2)), P(DE_PIE, 180, PIES, H(9, -9), codo="arriba")],
     carga=[{"t": "cable", "de": [112, -2]}])

# ---------------------------------------------------------------- hombros y brazos de pie

anim("press_militar", [P(DE_PIE, 180, PIES, H(7, 5), codo="abajo"), P(DE_PIE, 180, PIES, H(1, -30), codo="abajo")],
     [rack(gancho=puntos_ref(DE_PIE, 180)["hombro"][1] + 9, seguro=puntos_ref(DE_PIE, 180)["hombro"][1] + 12)],
     [{"t": "barra", "en": "mano"}])

anim("press_hombro_mancuernas", [P(DE_PIE, 180, PIES, H(3, -3), codo="abajo"), P(DE_PIE, 180, PIES, H(1, -30), codo="abajo")],
     carga=[{"t": "mancuerna"}])

anim("press_landmine", [P(DE_PIE, 175, PIES, H(5, 2), codo="abajo"), P(DE_PIE, 172, PIES, H(24, -19), codo="abajo")],
     carga=[{"t": "palanca", "de": [124, 95]}])

anim("elevaciones_frontales", [P(DE_PIE, 180, PIES, H(2, 31)), P(DE_PIE, 180, PIES, H(22, 22)), P(DE_PIE, 180, PIES, H(31, 0))],
     carga=[{"t": "mancuerna", "solo": 1}], vuelta=True, dur=0.6)

anim("remo_al_menton", [P(DE_PIE, 180, PIES, H(2, 31)), P(DE_PIE, 180, PIES, H(4, 4), codo="arriba")],
     carga=[{"t": "barra", "en": "mano"}])

def curl():
    # el antebrazo gira alrededor del codo, que se queda pegado al costado
    return [P(DE_PIE, 180, PIES, H(1, 31)), P(DE_PIE, 180, PIES, H(12, 26)), P(DE_PIE, 180, PIES, H(15, 15)), P(DE_PIE, 180, PIES, H(8, 4))]


anim("curl_barra", curl(), carga=[{"t": "barra", "en": "mano"}], vuelta=True, dur=0.45)
anim("curl_mancuernas", curl(), carga=[{"t": "mancuerna"}], vuelta=True, dur=0.45)
anim("curl_polea", curl(), carga=[{"t": "cable", "de": [84, 94]}], vuelta=True, dur=0.45)

anim("extension_polea", [P(DE_PIE, 176, PIES, H(14, 13), codo="atras"), P(DE_PIE, 176, PIES, H(3, 31), codo="atras")],
     carga=[{"t": "cable", "de": [74, -20]}])

anim("extension_sobre_cabeza", [P(DE_PIE, 180, PIES, H(-9, -11), codo="arriba"), P(DE_PIE, 180, PIES, H(1, -31), codo="arriba")],
     carga=[{"t": "mancuerna", "solo": 1}])

anim("patada_triceps", [P((48, 58), 98, (42, TOB), H(-10, 13), p2=(88, 72), m2=(90, 74), rod2="abajo", pt2=-90, codo="arriba", codo2="atras"),
                        P((48, 58), 98, (42, TOB), H(-30, 4), p2=(88, 72), m2=(90, 74), rod2="abajo", pt2=-90, codo="arriba", codo2="atras")],
     [{"t": "banco", "x": 66, "x2": 106, "y": 74}], [{"t": "mancuerna", "solo": 1}])

anim("paseo_granjero", [P((60, CAD + 1), 180, (70, TOB), H(1, 31), p2=(50, TOB - 1), pt2=60),
                        P((60, CAD), 180, (60, TOB), H(1, 31)),
                        P((60, CAD + 1), 180, (50, TOB - 1), H(1, 31), p2=(70, TOB), pt=60),
                        P((60, CAD), 180, (60, TOB), H(1, 31))],
     carga=[{"t": "mancuerna"}], dur=0.45)

# ---------------------------------------------------------------- abdomen

anim("crunch", [P((62, 93), -90, (80, TOB), R("pecho", 0, -2), rod="arriba"),
                P((62, 93), -122, (80, TOB), R("pecho", 0, -2), rod="arriba")])

anim("rueda_abdominal", [P((52, 70), 135, (28, 94), (80, 90), rod="abajo", pt=-150),
                         P((60, 84), 100, (28, 94), (110, 90), rod="abajo", pt=-150)],
     carga=[{"t": "rueda"}], dur=1.2)


# ---------------------------------------------------------------- estiramientos (posturas que se mantienen, con un leve vaivén)

PARED_DCHA = {"t": "linea", "a": [102, SUELO], "b": [102, -10], "g": 3}
PARED_IZDA = {"t": "linea", "a": [28, SUELO], "b": [28, -10], "g": 3}
LENTO = 2.2

anim("est_cuadriceps", [P(DE_PIE, 180, PIES, H(30, 4), p2=(54, 52), m2=(54, 52), rod="adelante", rod2="abajo", pt2=-120),
                        P(DE_PIE, 178, PIES, H(30, 4), p2=(53, 49), m2=(53, 49), rod="adelante", rod2="abajo", pt2=-120)],
     [{"t": "linea", "a": [94, SUELO], "b": [94, -10], "g": 3}], dur=LENTO)

anim("est_flexor_cadera", [P((57, 74), 182, (78, TOB), H(14, 26), p2=(34, 94), pt2=-80, rod2="abajo"),
                           P((61, 76), 186, (78, TOB), H(14, 26), p2=(34, 94), pt2=-80, rod2="abajo")], dur=LENTO)

anim("est_isquios", [P((40, 92), 150, (86, 94), (80, 72), pt=160),
                     P((40, 92), 128, (86, 94), (86, 86), pt=160)], dur=LENTO)

anim("est_gluteo", [P((64, 93), -90, (64, 70), (56, 76), p2=(109, 94), rod="atras", rod2="arriba", pt=160, pt2=160, codo="arriba"),
                    P((64, 93), -90, (60, 69), (52, 74), p2=(109, 94), rod="atras", rod2="arriba", pt=160, pt2=160, codo="arriba")], dur=LENTO)

anim("est_lumbar", [P((64, 93), -90, (64, 70), (56, 76), rod="atras", pt=160, codo="arriba"),
                    P((64, 92), -94, (60, 69), (52, 74), rod="atras", pt=160, codo="arriba")], dur=LENTO)

anim("est_gemelo", [P((55, 57), 152, (76, TOB), (100, 30), p2=(30, TOB), pt2=90),
                    P((58, 59), 145, (76, TOB), (100, 34), p2=(30, TOB), pt2=90)], [PARED_DCHA], dur=LENTO)

anim("est_pecho", [P(DE_PIE, 180, (66, TOB), (30, 22), p2=(54, TOB), m2=H(2, 31), codo="abajo"),
                   P((62, 51), 176, (68, TOB), (30, 22), p2=(56, TOB), m2=H(2, 31), codo="abajo")], [PARED_IZDA], dur=LENTO)

anim("est_biceps", [P(DE_PIE, 180, (66, TOB), (30, 30), p2=(54, TOB), m2=H(2, 31)),
                    P((62, 51), 176, (68, TOB), (30, 30), p2=(56, TOB), m2=H(2, 31))], [PARED_IZDA], dur=LENTO)

anim("est_dorsal", [P((46, 55), 96, (58, TOB), (104, 56)), P((42, 57), 92, (56, TOB), (104, 58))],
     [{"t": "linea", "a": [107, SUELO], "b": [107, -10], "g": 3}], dur=LENTO)

anim("est_nino", [P((40, 87), 104, (40, 95), (104, 93), pt=-90), P((39, 89), 98, (40, 95), (104, 93), pt=-90)], dur=LENTO)

anim("est_cobra", [P((58, 93), 118, (14, 94), (80, 95), pt=-95, codo="atras"),
                   P((58, 93), 142, (14, 94), (80, 95), pt=-95, codo="atras")], dur=LENTO)

anim("est_triceps", [P(DE_PIE, 180, PIES, H(-5, -11), m2=H(4, -20), codo="arriba", codo2="arriba"),
                     P(DE_PIE, 180, PIES, H(-6, -8), m2=H(3, -17), codo="arriba", codo2="arriba")], dur=LENTO)


# ---------------------------------------------------------------- qué animación usa cada ejercicio

EJERCICIOS = {
    "sentadilla": "sentadilla_barra", "sentadilla_frontal": "sentadilla_frontal", "sentadilla_goblet": "sentadilla_goblet",
    "sentadilla_aire": "sentadilla_aire", "gemelos_barra": "gemelos_barra", "gemelos_pie": "gemelos_pie",
    "zancadas": "zancada_mancuernas", "zancada_barra": "zancada_barra", "sentadilla_bulgara": "sentadilla_bulgara",
    "peso_muerto": "peso_muerto", "rack_pull": "rack_pull", "peso_muerto_rumano": "peso_muerto_rumano",
    "buenos_dias": "buenos_dias", "swing_kettlebell": "swing_kettlebell", "hip_thrust": "hip_thrust",
    "puente_gluteo": "puente_gluteo", "nordico": "nordico", "prensa": "prensa", "extension_cuadriceps": "extension_cuadriceps",
    "curl_femoral_tumbado": "curl_femoral_tumbado",
    "press_banca": "press_banca", "press_cerrado": "press_banca", "press_mancuernas": "press_mancuernas",
    "press_inclinado_barra": "press_inclinado_barra", "press_inclinado_mancuernas": "press_inclinado_mancuernas",
    "press_frances": "press_frances", "flexiones": "flexiones", "plancha": "plancha", "fondos": "fondos",
    "fondos_banco": "fondos_banco",
    "dominadas": "dominadas", "chin_ups": "dominadas", "colgado_barra": "colgado_barra", "elevaciones_piernas": "elevaciones_piernas",
    "remo_invertido": "remo_invertido", "remo_trx": "remo_trx", "remo_barra": "remo_barra", "remo_mancuerna": "remo_mancuerna", "remo_t": "remo_t",
    "jalon": "jalon", "jalon_estrecho": "jalon", "remo_polea": "remo_polea", "remo_maquina": "remo_polea", "face_pull": "face_pull",
    "press_militar": "press_militar", "press_hombro_mancuernas": "press_hombro_mancuernas", "press_arnold": "press_hombro_mancuernas",
    "press_landmine": "press_landmine", "elevaciones_frontales": "elevaciones_frontales", "remo_al_menton": "remo_al_menton",
    "curl_barra": "curl_barra", "curl_barra_z": "curl_barra", "curl_invertido": "curl_barra", "curl_mancuernas": "curl_mancuernas",
    "curl_martillo": "curl_mancuernas", "curl_polea": "curl_polea",
    "extension_polea": "extension_polea", "extension_cuerda": "extension_polea", "extension_sobre_cabeza": "extension_sobre_cabeza",
    "patada_triceps": "patada_triceps", "paseo_granjero": "paseo_granjero",
    "crunch": "crunch", "rueda_abdominal": "rueda_abdominal",
    **{k: k for k in ("est_cuadriceps", "est_flexor_cadera", "est_isquios", "est_gluteo", "est_lumbar", "est_gemelo", "est_pecho",
                      "est_biceps", "est_dorsal", "est_nino", "est_cobra", "est_triceps")},
}


# ---------------------------------------------------------------- vista previa

def dibujar(nombre, a, frames, ruta):
    from PIL import Image, ImageDraw
    W, Hh, S = 260, 260, 2.0
    pasos = [esqueleto(a, *fr) for fr in frames]
    # encuadre común a todas las posturas
    pts = []
    for e in pasos:
        pts += [e[k] for k in ("cadera", "hombro", "cabeza", "rodilla", "tobillo", "punta", "rodilla2", "tobillo2", "codo", "mano", "codo2", "mano2")]
    for o in a.get("objetos", []):
        if o["t"] == "rack":
            pts += [(o["x"], o["arriba"]), (o["x2"], SUELO)]
        elif o["t"] == "banco":
            pts += [(o["x"], o["y"]), (o["x2"], SUELO)]
        elif o["t"] == "linea":
            pts += [tuple(o["a"]), tuple(o["b"])]
        elif o["t"] == "rect":
            pts += [(o["x"], o["y"]), (o["x"] + o["w"], o["y"] + o["h"])]
    if a.get("suelo", True):
        pts.append((pts[0][0], SUELO))
    minx = min(p[0] for p in pts) - 12; maxx = max(p[0] for p in pts) + 12
    miny = min(p[1] for p in pts) - 12; maxy = max(p[1] for p in pts) + 8
    esc = min(W / (maxx - minx), Hh / (maxy - miny))
    img = Image.new("RGB", (W * len(pasos), Hh + 20), (24, 24, 28))
    dr = ImageDraw.Draw(img)
    for i, e in enumerate(pasos):
        ox = i * W

        def T(p):
            return (ox + (p[0] - minx) * esc, (p[1] - miny) * esc)

        def L(p, q, col, w):
            dr.line([T(p), T(q)], fill=col, width=max(1, int(w * esc)))

        def C(p, r, col, fill=False, w=1.5):
            x, y = T(p)
            rr = r * esc
            if fill:
                dr.ellipse([x - rr, y - rr, x + rr, y + rr], fill=col)
            else:
                dr.ellipse([x - rr, y - rr, x + rr, y + rr], outline=col, width=max(1, int(w * esc)))

        gris, tenue, cuerpo, naranja = (80, 80, 88), (120, 120, 128), (240, 240, 240), (255, 122, 26)
        if a.get("suelo", True):
            L((minx, SUELO), (maxx, SUELO), gris, 1)
        for o in a.get("objetos", []):
            if o["t"] == "rack":
                for x in (o["x"], o["x2"]):
                    L((x, o["arriba"]), (x, SUELO), gris, 2.2)
                L((o["x"], o["arriba"]), (o["x2"], o["arriba"]), gris, 2.2)
                if "gancho" in o:
                    L((o["x2"] - 4, o["gancho"]), (o["x2"], o["gancho"]), (150, 150, 160), 2)
                    L((o["x"], o["gancho"]), (o["x"] + 4, o["gancho"]), (150, 150, 160), 2)
                if "seguro" in o:
                    L((o["x"], o["seguro"]), (o["x2"], o["seguro"]), (150, 150, 160), 1.6)
            elif o["t"] == "banco":
                L((o["x"], o["y"]), (o["x2"], o["y"]), gris, 4)
                for x in (o["x"] + 4, o["x2"] - 4):
                    L((x, o["y"]), (x, SUELO), gris, 2.5)
            elif o["t"] == "linea":
                L(tuple(o["a"]), tuple(o["b"]), gris, o.get("g", 3))
            elif o["t"] == "rect":
                x0, y0 = T((o["x"], o["y"])); x1, y1 = T((o["x"] + o["w"], o["y"] + o["h"]))
                dr.rectangle([x0, y0, x1, y1], fill=gris)
            elif o["t"] == "barrafija":
                C((o["x"], o["y"]), 1.6, (150, 150, 160), True)
        # extremidades del fondo
        L(e["cadera"], e["rodilla2"], tenue, 3.2); L(e["rodilla2"], e["tobillo2"], tenue, 3.2); L(e["tobillo2"], e["punta2"], tenue, 2.6)
        L(e["hombro"], e["codo2"], tenue, 3.0); L(e["codo2"], e["mano2"], tenue, 3.0)
        for c in a.get("carga", []):
            if c["t"] == "mancuerna" and not c.get("solo"):
                C(e["mano2"], 3.2, (170, 90, 30), True)
        L(e["cadera"], e["hombro"], cuerpo, 3.6)
        L(e["hombro"], e["cabeza"], cuerpo, 2.6)
        C(e["cabeza"], CABEZA, cuerpo, True)
        L(e["cadera"], e["rodilla"], cuerpo, 3.4); L(e["rodilla"], e["tobillo"], cuerpo, 3.4); L(e["tobillo"], e["punta"], cuerpo, 2.8)
        for c in a.get("carga", []):
            t = c["t"]
            if t == "barra":
                p = e["mano"] if c["en"] == "mano" else e["refs"][c["en"]]
                C(p, 8, naranja, False, 2.2); C(p, 1.6, naranja, True)
            elif t == "mancuerna":
                C(e["mano"], 3.2, naranja, True)
            elif t == "kettlebell":
                C(add(e["mano"], (0, 4)), 4, naranja, True)
            elif t == "cable":
                L(tuple(c["de"]), e["mano"], naranja, 1); C(tuple(c["de"]), 2.4, gris, True)
            elif t == "palanca":
                L(tuple(c["de"]), e["mano"], naranja, 2.2); C(lerp(tuple(c["de"]), e["mano"], 0.85), 7, naranja, False, 2)
            elif t == "rueda":
                C(add(e["mano"], (0, 3)), 4, naranja, False, 2)
            elif t == "rodillo":
                C(e["tobillo"], 3.4, gris, True)
            elif t == "plataforma":
                u = d(c["ang"])
                L(add(e["punta"], u, -9), add(e["punta"], u, 9), naranja, 3)
        L(e["hombro"], e["codo"], cuerpo, 3.2); L(e["codo"], e["mano"], cuerpo, 3.2)
        dr.text((ox + 4, Hh + 4), f"{nombre} {i}", fill=(200, 200, 200))
    img.save(ruta)


def comprobar():
    for ej, an in EJERCICIOS.items():
        assert an in ANIM, (ej, an)


if __name__ == "__main__":
    comprobar()
    base = os.path.dirname(os.path.abspath(__file__))
    salida = os.path.join(base, "..", "app", "src", "main", "assets", "animaciones.json")
    with open(salida, "w") as f:
        json.dump({"animaciones": ANIM, "ejercicios": EJERCICIOS}, f, ensure_ascii=False, separators=(",", ":"))
    print("escrito", os.path.normpath(salida), len(ANIM), "animaciones,", len(EJERCICIOS), "ejercicios")
    if "--vista" in sys.argv:
        dest = sys.argv[sys.argv.index("--vista") + 1]
        os.makedirs(dest, exist_ok=True)
        solo = sys.argv[sys.argv.index("--solo") + 1].split(",") if "--solo" in sys.argv else None
        for n, a in ANIM.items():
            if solo and n not in solo:
                continue
            ps = a["poses"]
            frames = []
            for i in range(len(ps)):
                frames.append((ps[i], ps[(i + 1) % len(ps)], 0.0))
                if len(ps) == 2 and i == 0:
                    frames.append((ps[0], ps[1], 0.5))
            dibujar(n, a, frames, os.path.join(dest, n + ".png"))
