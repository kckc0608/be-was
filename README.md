# be-was-2025
코드스쿼드 백엔드 교육용 WAS 2025 개정판

# 학습한 내용
## 12/29 ~ 12/30
### 1. Buffered Reader 의 `readLine()` 메서드에서 데이터를 읽어오지 않는 문제 해결
request 데이터를 읽어 파싱하던 중, `readLine()` 메서드의 호출 이후 다음 코드가 실행되지 않는 현상이 발생하였습니다.

```java
/**
 * Reads a line of text.  A line is considered to be terminated by any one
 * of a line feed ('\n'), a carriage return ('\r'), a carriage return
 * followed immediately by a line feed, or by reaching the end-of-file
 * (EOF).
 *
 * @return     A String containing the contents of the line, not including
 *             any line-termination characters, or null if the end of the
 *             stream has been reached without reading any characters
 *
 * @throws     IOException  If an I/O error occurs
 *
 * @see java.nio.file.Files#readAllLines
 */
public String readLine() throws IOException {
    return readLine(false, null);
}
```
`readLine()` 메서드에 대한 설명을 보면, `\n`, `\r`, `\n\r` 을 만나거나, EOF 를 만나면 한 줄이 끝난 것으로 판별하며, line 으로 판별한 문자열을 **개행문자를 제외하고** 응답한다고 되어있습니다.
만약 아무런 캐릭터를 읽지 못하고 stream 의 끝에 도달했다면 `null` 을 응답합니다.

처음에는 이 내용을 보고 다음과 같이 구현하였습니다.

```java
while (true) {
    String line = br.readLine();
    if (line == null) {
        break;
    }
    // ... 
}
```
하지만 실제로 웹 서버를 실행해보니, 일부 요청에서 response 를 내보내지 않는 문제가 발생하였고, 디버깅을 한 결과 `readLine()` 메서드의 호출 이후로 다음 코드가 실행되지 않는 것을 확인하였습니다.
내부 코드를 따라가자 `readLine()` 메서드는 내부적으로 오버로딩된 다른 `readLine(false, null)` 를 호출합니다.
첫 번째 매개변수는 boolean 타입의 `ignoreLF` 로 다음 `\n` 문자를 스킵할 지 여부를 결정합니다. 위 호출에서는 false 이므로 스킵하지 않습니다.
두 번째 매개변수는 boolean[] 타입의 'term' 으로 output parameter 입니다.
line 을 읽는 중 line 터미네이터를 만났는지 여부를 0번 인덱스 위치에 `true / false` 로 저장합니다.   
(*참고 - 자바에서는 이렇게 out parameter를 사용하기 위해 기본타입의 배열을 활용합니다. boolean 또는 Boolean 의 경우에는 immutable 데이터를 복사하여 넘기기 때문에, 중간에 파라미터 값을 수정할 수 없어 out parameter 로 쓸 수 없기 때문입니다.)
하지만 오버로딩된 `readLine()` 메서드에서는 이 파라미터에 `null` 을 전달하여 호출하였으므로 지금은 이 변수를 고려하지 않겠습니다.

오버로딩된 `readLine()` 메서드의 로직을 계속해서 따라가보면 다음과 같습니다.

```java
bufferLoop:
for (;;){

    if(nextChar >= nChars)
        fill();
    if(nextChar >= nChars) { /* EOF */
        if(s != null && s.length() > 0)
            return s.toString();
        else
            return null;
    }
    
    // ....
}
```

(*참고 `bufferLoop:` 파트는 자바에서 `break` 또는 `continue` 구문을 호출할 때 함께 명시가능한 라벨을 나타냅니다. 라벨을 명시하면 반복문을 탈출할 때 해당 라벨이 있는 쪽까지 한번에 반복문을 빠져나올 수 있습니다.)   
`nextChar` 변수는 현재 커서가 가리키는 버퍼 내에서 읽어들을 데이터 위치   
`nChar` 변수는 현재 버퍼에 들어있는 값이 유효한 데이터의 크기 입니다.
`nextChar >= nChar` 라면 버퍼에 있는 모든 데이터를 읽어들였다는 뜻이므로, 새로 버퍼를 채우기 위해 `fill()` 메서드를 호출합니다.
이 메서드를 호출했음에도 여전히 `nextChar >= nChar` 조건을 만족한다면 모든 line 데이터를 다 읽어들였다는 뜻이므로 지금까지 읽은 데이터를 문자열로 반환하거나, EOF 를 만났다는 뜻으로 보고 `null` 을 응답합니다.

이때 메서드가 중간에 동작을 하지 않았던 원인은 `fill()` 메서드 내부에 있었기 때문에 이 메서드를 더 자세히 보겠습니다.

```java
// ...
int n;
do {
    n = in.read(cb, dst, cb.length - dst);
} while (n == 0);
if (n > 0) {
    nChars = dst + n;
    nextChar = dst;
}
```
메서드 로직의 하단부를 가져왔습니다.
하단부를 보면 in (BufferedReader를 생성할 때 넘겼던 Reader 객체)의 `read()` 메서드를 호출하여 데이터를 읽어들입니다.
이때 이 메서드의 반환값이 0이면 무한 루프를 도는데요

```java
/**
 * Reads characters into a portion of an array.  This method will block
 * until some input is available, an I/O error occurs, or the end of the
 * stream is reached.
 *
 * <p> If {@code len} is zero, then no characters are read and {@code 0} is
 * returned; otherwise, there is an attempt to read at least one character.
 * If no character is available because the stream is at its end, the value
 * {@code -1} is returned; otherwise, at least one character is read and
 * stored into {@code cbuf}.
 *
 * @param      cbuf  Destination buffer
 * @param      off   Offset at which to start storing characters
 * @param      len   Maximum number of characters to read
 *
 * @return     The number of characters read, or -1 if the end of the
 *             stream has been reached
 *
 * @throws     IndexOutOfBoundsException
 *             If {@code off} is negative, or {@code len} is negative,
 *             or {@code len} is greater than {@code cbuf.length - off}
 * @throws     IOException  If an I/O error occurs
 */
public abstract int read(char[] cbuf, int off, int len) throws IOException;
```
처음에는 읽어들인 문자가 없어 0을 응답하는 문제로 무한 반복을 도는 것으로 의심했습니다.
하지만 디버거를 사용하여 실행을 돌려보자 이 메서드를 호출할 때 프로그램 흐름이 block 되면서 멈추었습니다.
추상 클래스라서 구현은 확인할 수 없었지만, 메서드 설명에서도 `This method will block until some input is available, an I/O error occurs, or the end of the stream is reached.` 부분을 통해 이 메서드가 input 이 available 해지거나, I/O 에러가 나거나, EOF에 도달할 때까지 block 될 수 있다는 것을 알 수 있었습니다.

이제 문제의 원인이 메서드에서 available input 을 받지 못해 block 되는데 있음을 알았으니 해결책을 찾아야 합니다.
제가 처음으로 문제를 해결한 방법은 BufferedReader의 `ready()` 메서드를 활용한 block 판별이었는데요.

```java
/**
 * Tells whether this stream is ready to be read.  A buffered character
 * stream is ready if the buffer is not empty, or if the underlying
 * character stream is ready.
 *
 * @throws     IOException  If an I/O error occurs
 */
public boolean ready() throws IOException {
    // ...
}
```
`ready()` 메서드는 버퍼 내부에 읽어들일 데이터가 남아있거나 stream 이 데이터를 읽어들일 준비가 되어있는지 판별합니다.
현재 상황은 버퍼에 있는 모든 데이터를 다 읽어들인 후, 추가로 데이터를 읽어들이려고 할 때 block 되어 문제가 발생했었기 때문에, 이 메서드를 활용하여 문제를 해결할 수 있었습니다.
웹서버를 만들고 있는 상황에서 이 메서드 설명이 가리키는 '스트림 내부 버퍼'는 소켓 버퍼였는데요.
```java
@Override
protected int available() throws IOException {
    synchronized (stateLock) {
        ensureOpenAndConnected();
        if (isInputClosed) {
            return 0;
        } else {
            return Net.available(fd);
        }
    }
}
```
여러 메서드를 내부적으로 호출하면서, 최종적으로 Socket 클래스의 `available()` 메서드를 호출합니다.
소켓은 계속해서 열려있고 연결된 상태였기 때문에, `Net.available(fd);` 코드가 호출됩니다.

```java
    /**
     * Return the number of bytes in the socket input buffer.
     */
    static native int available(FileDescriptor fd) throws IOException;
```

이 코드는 소켓 input buffer 에 남아있는 바이트 수를 리턴하는데, 버퍼 내에 읽어들일 데이터가 없으므로 0을 return 하고, 이 값이 상위 호출 스택으로 줄줄이 return 되면서 최종적으로 `ready()` 메서드의 반환값을 false 로 만들었습니다.

하지만 이 방법으로는 문제를 완벽하게 해결할 수 없다고 생각했습니다.
그 이유는 '소켓 버퍼가 비어있는 이유' 가 정말 데이터를 다 읽어들여서 일 수도 있겠지만, 네트워크 속도의 문제로 읽어야 할 데이터가 아직 도착하지 않은 상황일 수도 있기 때문입니다.
그래서 읽어들여야 할 전체 데이터의 정확한 크기를 파악하기 위해 http 의 `request header` 를 활용하기로 결정하였습니다.

`HTTP Request` 는 header 와 body 로 구분되며, 이 두 값은 한 줄의 공백으로 구분되어 있습니다.
현재 코드에서는 빈 공백줄을 읽어들여 header를 모두 읽어들였음을 판별하는 부분까지 구현해둔 상황입니다.

현재 GET 요청을 보내는 상황에서는 request body 에 다른 데이터가 존재하지 않는 상황인데요, 이는 http request header 의 `Content-Length` 헤더의 부재로부터도 확인할 수 있습니다.
따라서 `Content-Length` 헤더가 있다면 그 길이만큼 데이터를 읽어들이고, 이 헤더가 없다면 request body 가 없는 것으로 간주, 데이터 조회를 멈추도록 코드를 작성하였습니다.

```java
boolean isReadAll = false;
while (true) {
    if (isReadAll) {
        break;
    }
    String line = br.readLine();
    if (line == null) {
        break;
    }
    
    if (!isHeaderFound && line.isBlank()) {
        isHeaderFound = true;
    }
    
    if (isHeaderFound) {
        isReadAll = !headers.containsKey("Content-Length");
    }
    // ...
}
```

현재 웹서버 구현 단계에서는 body 를 고려하지 않아서, 간단하게 `Content-Length` 헤더가 없을 때 헤더를 모두 읽어들였다면 데이터 수신을 기다리지 않도록 구현하였습니다.

### 2. JVM Thread Model
#### Green Thread
- JDK 1.1 ~ 1.2 에서 잠깐 쓰였던 스레드 모델
- 스레드의 생성과 관리를 JVM 이 하는 방식 (즉, **User-Level Thread**)
- 운영체제가 제공하는 스레드는 1개, JVM 의 관리하는 스레드는 N개로, **1:N 관계**
- 구현이 쉽다는 장점이 있다. (동기화 자원 공유가 쉬움)
- 멀티코어 CPU 에서 성능 향상이 크지 않아, JDK 1.3 부터 Platform Thread 방식으로 대체됨.
  멀티코어에서는 native thread 성능이 더 좋고, 여러 스레드의 상태를 JVM 에서 관리하는데 어려움이 있었다고 함.
- [참고1](https://en.wikipedia.org/wiki/Green_thread), [참고2](https://www.geeksforgeeks.org/java/green-vs-native-threads-and-deprecated-methods-in-java/)

#### Platform Thread (Native Thread Model)
- JDK 1.3 부터 현재에 이르러서도 쓰이고 있는 스레드 모델
- 하나의 JVM 스레드가 하나의 OS 스레드(Kernal-Level Thread)를 래핑하여 사용하는 방식 (**1:1 관계**)
- 따라서 이용 가능한 스레드의 수도 OS의 스레드 수에 종속적
- JVM 이 OS 의 시스템콜을 사용하여 스레드 생성, 삭제 등을 지시할 때, C++로 작성된 네이티브 코드를 JVM 이 호출할 수 있도록 만든 JNI(Java Native Interface) 라는 기능을 이용
- 스레드의 관리 (스케쥴링 등)는 JVM이, 스레드의 생성, 실행 등은 OS가 담당

#### Virtual Thread
- JDK 21 부터 등장한 개념
- 하나의 플랫폼 Thread 안에 여러개의 가상 스레드가 존재하는 개념
- Kernal Level Thread : User Level Thread : Virtual Thread = 1 : 1 : N
- Heap 영역에 여러개의 Virtual Thread 를 만들어두고 (이 때의 스레드는 unmounted 상태), 실행할 스레드를 Platform Thread 위에 마운트하여 실행하는 방식으로 컨텍스트 스위칭
- 따라서 OS 레벨에서의 컨텍스트 스위칭보다 비용이 적게 들어감
- [참고1](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html#GUID-2BCFC2DD-7D84-4B0C-9222-97F9C7C6C521), [참고2](https://d2.naver.com/helloworld/1203723)

# 추가 정리할 내용
- Virtual Thread 보강
- JDK nio 개념
- MIME 타입 정리