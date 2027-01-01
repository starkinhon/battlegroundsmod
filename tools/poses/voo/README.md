# Voo livre

`voo.js` é a fonte das animações do voo livre (aprovadas pelo Stark em 01/01/2027): a prévia roda esse arquivo e o mod
(`client/FlightMotion`) é o porte dele linha a linha.

- Mudou só pose ou tempo: editar `voo.js` e rodar `node tools/poses/voo/para_java.js`, que reescreve `FlightMotionData.java`.
- Mudou a conta (`Voo`, `monta`, `cruza`): mudar também em `FlightMotion.java`.
- Ver no jogo: `gradlew runClient -Pmundo=SoulsDev -Proteiro=voo-novo`.

Precisa de `three@0.160.0`. O voo de combate continua em `FlightPoseData`.
