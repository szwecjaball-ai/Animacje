# Animacje z Mo' Bends 26.4 (port: Skaffy, licencja LGPLv3)

W tym JAR-ze nie ma plików animacji (JSON itp.). Animacje są liczone w kodzie Javy.
Poniżej kod zdekompilowany Vineflowerem (nazwy i komentarze mogą różnić się od oryginału).

## anim/bit/ (ruch i pozy)
- StandBit – stanie (oddech, przykucnięcie po lądowaniu)
- WalkBit, SprintBit – chód i sprint
- JumpBit, SprintJumpBit, FallingBit – skok, skok w sprincie, spadanie
- SneakBit – skradanie (warstwa na chodzie/staniu)
- SwimBit, LadderClimbBit – pływanie, drabina
- FlyingBit, ElytraBit – latanie, elytra
- SittingBit, SleepingBit – siedzenie, spanie
- CapeBit – peleryna

## Walka
- AttackStanceBit, AttackStanceSprintBit – postawa z mieczem
- SlashUpBit, SlashSweepBit, SlashInwardBit, WhirlSlashBit – cięcia w kombo
- FistGuardBit, PunchBit – garda i ciosy pięściami

## anim/bit/item/ (akcje z przedmiotami)
- SwordAction, PunchingAction, ToolAction, SpearAction
- BowAction, CrossbowAction, ShieldAction
- ActionController – wybiera akcję

## Pozostałe
- anim/PlayerAnimator – kiedy która animacja się włącza
- math/ – kwaterniony i wygładzanie
- render/ – zginane modele (łokcie, kolana) i peleryna

Kąty w animacjach są w stopniach.
