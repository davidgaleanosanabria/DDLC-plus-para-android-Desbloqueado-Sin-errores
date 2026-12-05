# =====================================================================
# zzz_force_plus.rpy — fuerza contenido Plus y desbloquea todo
# Solo para ejecución en JoiPlay (build de PC). No sustituye nada.
# =====================================================================

init 10 python:

    # Red de seguridad por si el entorno se detecta como móvil:
    # esto cortocircuita iap.has_purchased() antes de que se llame.
    plus_persistent.plus_purchased = True
    plus_purchased = True

    # La consola no sirve en Android, pero debug_* exige developer.
    config.developer = True

    if not plus_persistent.force_plus_done:
        plus_persistent.force_plus_done = True

        # Sin Steam ni Play Games, grant/sync por cada entrada es ruido.
        _grant_orig = achievement.grant
        _sync_orig = achievement.sync
        achievement.grant = lambda *a, **k: None
        achievement.sync = lambda *a, **k: None

        try:
            debug_unlock_all()
            # debug_clear_plus_persistent deja side_stories_read en False,
            # y el epílogo exige haberlas leído: las marcamos y re-evaluamos.
            plus_persistent.side_stories_read = [True, True, True, True, True, True]
            check_domino_unlocks()
            plus_persistent.save()
            renpy.save_persistent()
            print("FORCE PLUS: OK")
        except Exception as e:
            print("FORCE PLUS ERROR: %r" % (e,))
        finally:
            achievement.grant = _grant_orig
            achievement.sync = _sync_orig

        # Objetivo alcanzado: de aquí en adelante no se repite.
        plus_persistent.force_plus_done = True
        plus_persistent.save()